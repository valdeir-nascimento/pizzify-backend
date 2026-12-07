package com.pizzify.inventory.integration;

import com.pizzify.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Inventory integration (US1)")
class InventoryIT extends AbstractIntegrationTest {

    private String createStockItemPayload(final String name) {
        return """
            {"name":"%s","unitOfMeasure":"KILOGRAM","minimumQuantity":5.000}
            """.formatted(name);
    }

    private String createStockItemAndGetId(final String name) throws Exception {
        final String response = mockMvc.perform(post("/api/v1/stock-items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createStockItemPayload(name)))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    private String createCategoryAndGetId(final String name) throws Exception {
        final String response = mockMvc.perform(post("/api/v1/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"%s\"}".formatted(name)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    private String createProductAndGetId(final String name, final String categoryId) throws Exception {
        final String response = mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"%s","description":"descrição","categoryId":"%s","price":39.90}
                    """.formatted(name, categoryId)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    private void entry(final String itemId, final String quantity) throws Exception {
        mockMvc.perform(post("/api/v1/stock-items/{id}/movements", itemId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\":\"ENTRY\",\"quantity\":%s}".formatted(quantity)))
            .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Creates an active item with zero balance")
    void givenValidBody_whenCreating_thenActiveWithZeroBalance() throws Exception {
        mockMvc.perform(post("/api/v1/stock-items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createStockItemPayload("Farinha de Trigo")))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("ACTIVE"))
            .andExpect(jsonPath("$.currentQuantity").value(0))
            .andExpect(jsonPath("$.belowMinimum").value(true));
    }

    @Test
    @DisplayName("Gets, updates, activates and deactivates an item")
    void givenItem_whenManaging_thenReflectsChanges() throws Exception {
        final String id = createStockItemAndGetId("Molho de Tomate");

        mockMvc.perform(get("/api/v1/stock-items/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Molho de Tomate"));

        mockMvc.perform(put("/api/v1/stock-items/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Molho Pomodoro","unitOfMeasure":"KILOGRAM","minimumQuantity":3.000}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Molho Pomodoro"))
            .andExpect(jsonPath("$.minimumQuantity").value(3.000));

        mockMvc.perform(post("/api/v1/stock-items/{id}/deactivate", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("INACTIVE"));

        mockMvc.perform(post("/api/v1/stock-items/{id}/activate", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("Lists items filtered by name")
    void givenItems_whenListingByName_thenReturnsMatches() throws Exception {
        createStockItemAndGetId("Queijo Muçarela");

        mockMvc.perform(get("/api/v1/stock-items").param("name", "queijo"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
    }

    @Test
    @DisplayName("Rejects a duplicated name with 409")
    void givenExistingName_whenCreatingAgain_thenReturn409() throws Exception {
        createStockItemAndGetId("Orégano");

        mockMvc.perform(post("/api/v1/stock-items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createStockItemPayload("Orégano")))
            .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Entry/issue/adjust accumulate the balance")
    void givenMovements_whenRegistering_thenBalanceAccumulates() throws Exception {
        final String id = createStockItemAndGetId("Azeite");

        mockMvc.perform(post("/api/v1/stock-items/{id}/movements", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"type":"ENTRY","quantity":10.000}
                    """))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/stock-items/{id}/movements", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"type":"ISSUE","quantity":4.000}
                    """))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/stock-items/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.currentQuantity").value(6.000));

        mockMvc.perform(post("/api/v1/stock-items/{id}/adjust", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"countedQuantity":5.500,"reason":"contagem"}
                    """))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/stock-items/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.currentQuantity").value(5.500));
    }

    @Test
    @DisplayName("Lists low-stock items with rupture and missing-to-minimum (SC-004)")
    void givenItemBelowMinimum_whenListingLowStock_thenReported() throws Exception {
        final String id = createStockItemAndGetId("Manteiga");

        // Recém-criado: saldo 0 < mínimo 5 → abaixo do mínimo e em ruptura (saldo ≤ 0).
        mockMvc.perform(get("/api/v1/stock-items/low-stock"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.id == '%s')].rupture".formatted(id)).value(org.hamcrest.Matchers.hasItem(true)))
            .andExpect(jsonPath("$[?(@.id == '%s')].missingToMinimum".formatted(id))
                .value(org.hamcrest.Matchers.hasItem(5.000)));

        mockMvc.perform(post("/api/v1/stock-items/{id}/movements", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"type":"ENTRY","quantity":3.000}
                    """))
            .andExpect(status().isCreated());

        // Saldo 3 < mínimo 5 → ainda abaixo do mínimo, mas fora de ruptura (saldo > 0).
        mockMvc.perform(get("/api/v1/stock-items/low-stock"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.id == '%s')].rupture".formatted(id)).value(org.hamcrest.Matchers.hasItem(false)))
            .andExpect(jsonPath("$[?(@.id == '%s')].missingToMinimum".formatted(id))
                .value(org.hamcrest.Matchers.hasItem(2.000)));
    }

    @Test
    @DisplayName("Defines and reads a product recipe; rejects an inexistent product (US5)")
    void givenProductAndItems_whenDefiningRecipe_thenStoredAndReadable() throws Exception {
        final String categoryId = createCategoryAndGetId("Pizzas011");
        final String productId = createProductAndGetId("Margherita011", categoryId);
        final String flourId = createStockItemAndGetId("Farinha011");
        final String cheeseId = createStockItemAndGetId("Muçarela011");

        final String recipeBody = """
            {"items":[
              {"stockItemId":"%s","quantityPerUnit":0.200},
              {"stockItemId":"%s","quantityPerUnit":0.150}
            ]}
            """.formatted(flourId, cheeseId);

        mockMvc.perform(put("/api/v1/recipes/{productId}", productId)
                .contentType(MediaType.APPLICATION_JSON).content(recipeBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.productId").value(productId))
            .andExpect(jsonPath("$.items.length()").value(2));

        mockMvc.perform(get("/api/v1/recipes/{productId}", productId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items.length()").value(2));

        // Produto inexistente → 422 (do ponto de vista do inventory, é dado inválido, não 404).
        mockMvc.perform(put("/api/v1/recipes/{productId}", java.util.UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"items":[{"stockItemId":"%s","quantityPerUnit":0.100}]}
                    """.formatted(flourId)))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("Registers the order consumption (idempotent), ignores no-recipe products, keeps the order untouched (US6)")
    void givenOrderWithRecipe_whenRegisteringConsumption_thenDebitedDedupedAndOrthogonal() throws Exception {
        final String categoryId = createCategoryAndGetId("Cardapio011");
        final String pizzaId = createProductAndGetId("Calabresa011", categoryId);
        final String drinkId = createProductAndGetId("Refri011", categoryId);
        final String flourId = createStockItemAndGetId("FarinhaBaixa011");
        entry(flourId, "0.300");

        // Ficha só para a pizza (0.200/unid.); o refri não tem ficha → será ignorado.
        mockMvc.perform(put("/api/v1/recipes/{productId}", pizzaId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"items":[{"stockItemId":"%s","quantityPerUnit":0.200}]}
                    """.formatted(flourId)))
            .andExpect(status().isOk());

        final String customerId = createCustomerAndGetId("Cliente011", "cliente011@pizzify.com");
        final String orderResponse = mockMvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"customerId":"%s","deliveryType":"PICKUP","items":[
                      {"productId":"%s","quantity":2},
                      {"productId":"%s","quantity":1}
                    ]}
                    """.formatted(customerId, pizzaId, drinkId)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        final String orderId = objectMapper.readTree(orderResponse).get("id").asText();

        // Baixa: 2 pizzas × 0.200 = 0.400 de farinha (saldo 0.300 → −0.100, ruptura permitida, 201);
        // refri sem ficha → linha ignorada.
        mockMvc.perform(post("/api/v1/order-consumptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\"}".formatted(orderId)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.orderId").value(orderId))
            .andExpect(jsonPath("$.lines[?(@.ignored == true)].productId").value(org.hamcrest.Matchers.hasItem(drinkId)))
            .andExpect(jsonPath("$.lines[?(@.stockItemId == '%s')].quantity".formatted(flourId))
                .value(org.hamcrest.Matchers.hasItem(0.400)));

        // Saldo debitado, inclusive negativo (ruptura).
        mockMvc.perform(get("/api/v1/stock-items/{id}", flourId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.currentQuantity").value(-0.100));

        // Repetir → 409 (dedup, 1 baixa por pedido).
        mockMvc.perform(post("/api/v1/order-consumptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\"}".formatted(orderId)))
            .andExpect(status().isConflict());

        // Consulta da baixa por pedido.
        mockMvc.perform(get("/api/v1/order-consumptions/by-order/{orderId}", orderId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.orderId").value(orderId));

        // Ortogonalidade (SC-007): o status do pedido no order permanece inalterado (nasce RECEIVED).
        mockMvc.perform(get("/api/v1/orders/{id}", orderId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("RECEIVED"));
    }

    @Test
    @DisplayName("Lists the movement history filtered by type (US4)")
    void givenMovements_whenListingHistoryByType_thenOnlyMatchingReturned() throws Exception {
        final String id = createStockItemAndGetId("Bacon");

        mockMvc.perform(post("/api/v1/stock-items/{id}/movements", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"type":"ENTRY","quantity":10.000,"reason":"compra"}
                    """))
            .andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/stock-items/{id}/movements", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"type":"ISSUE","quantity":4.000,"reason":"consumo"}
                    """))
            .andExpect(status().isCreated());

        // Sem filtro: as duas movimentações (entrada + saída).
        mockMvc.perform(get("/api/v1/stock-items/{id}/movements", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(2));

        // Filtrado por tipo: apenas a saída.
        mockMvc.perform(get("/api/v1/stock-items/{id}/movements", id).param("type", "ISSUE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].type").value("ISSUE"))
            .andExpect(jsonPath("$.content[0].quantity").value(4.000));
    }

    @Test
    @DisplayName("Returns 404 when listing the history of an inexistent item (US4)")
    void givenMissingItem_whenListingHistory_thenReturn404() throws Exception {
        mockMvc.perform(get("/api/v1/stock-items/{id}/movements", java.util.UUID.randomUUID()))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Issue beyond the balance is rejected and keeps the balance intact (SC-001)")
    void givenIssueBeyondBalance_whenRegistering_thenReturn422AndBalanceIntact() throws Exception {
        final String id = createStockItemAndGetId("Fermento Biológico");

        mockMvc.perform(post("/api/v1/stock-items/{id}/movements", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"type":"ENTRY","quantity":2.000}
                    """))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/stock-items/{id}/movements", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"type":"ISSUE","quantity":5.000}
                    """))
            .andExpect(status().isUnprocessableEntity());

        mockMvc.perform(get("/api/v1/stock-items/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.currentQuantity").value(2.000));
    }
}
