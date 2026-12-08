package com.pizzify.kitchen.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.pizzify.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("/api/v1/kitchen/tickets (integração)")
class KitchenProductionIT extends AbstractIntegrationTest {

    // ----- pré-condições reais (001/002/004/005) ------------------------------------------------

    private String[] createCustomerWithAddress(String name, String email) throws Exception {
        String response = mockMvc.perform(post("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(customerPayload(name, email)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        JsonNode node = objectMapper.readTree(response);
        return new String[]{node.get("id").asText(), node.get("addresses").get(0).get("id").asText()};
    }

    private String createCategoryAndGetId(String name) throws Exception {
        String response = mockMvc.perform(post("/api/v1/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"%s\"}".formatted(name)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    private String productPayload(String name, String categoryId, String price) {
        return """
            {"name":"%s","description":"descrição","categoryId":"%s","price":%s}
            """.formatted(name, categoryId, price);
    }

    private String createProductAndGetId(String name, String categoryId, String price) throws Exception {
        String response = mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(productPayload(name, categoryId, price)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    private String placeDeliveryOrderAndGetId(String customerId, String addressId, String productId, int quantity)
        throws Exception {
        String body = """
            {"customerId":"%s","deliveryType":"DELIVERY","addressId":"%s","items":[{"productId":"%s","quantity":%d}]}
            """.formatted(customerId, addressId, productId, quantity);
        String response = mockMvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    private void advanceOrder(String orderId) throws Exception {
        mockMvc.perform(post("/api/v1/orders/{id}/advance", orderId)).andExpect(status().isOk());
    }

    /** Registra um pedido de entrega e o avança uma etapa (RECEIVED -> PREPARING). */
    private String preparingOrder(String suffix) throws Exception {
        String[] customer = createCustomerWithAddress("Cliente " + suffix, "kit." + suffix + "@pizzify.com");
        String categoryId = createCategoryAndGetId("Cat" + suffix);
        String productId = createProductAndGetId("Margherita" + suffix, categoryId, "39.90");
        String orderId = placeDeliveryOrderAndGetId(customer[0], customer[1], productId, 2);
        mockMvc.perform(post("/api/v1/orders/{id}/advance", orderId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PREPARING"));
        return orderId;
    }

    // ----- kitchen -------------------------------------------------------------------------------

    private String openTicketAndGetId(String orderId) throws Exception {
        String response = mockMvc.perform(post("/api/v1/kitchen/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\"}".formatted(orderId)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    @Test
    @DisplayName("Opens a QUEUED ticket from a preparing order, copying the item snapshot")
    void givenPreparingOrder_whenOpening_thenQueuedWithSnapshot() throws Exception {
        String orderId = preparingOrder("open");

        mockMvc.perform(post("/api/v1/kitchen/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\"}".formatted(orderId)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.orderId").value(orderId))
            .andExpect(jsonPath("$.status").value("QUEUED"))
            .andExpect(jsonPath("$.openedAt").exists())
            .andExpect(jsonPath("$.items[0].productName").value("Margheritaopen"))
            .andExpect(jsonPath("$.items[0].quantity").value(2));
    }

    @Test
    @DisplayName("Rejects opening when the order is not in preparation (still RECEIVED)")
    void givenReceivedOrder_whenOpening_thenReturn422() throws Exception {
        String[] customer = createCustomerWithAddress("Rec", "kit.rec@pizzify.com");
        String categoryId = createCategoryAndGetId("CatRec");
        String productId = createProductAndGetId("MargheritaRec", categoryId, "39.90");
        String orderId = placeDeliveryOrderAndGetId(customer[0], customer[1], productId, 1);

        // Erro de validação: a API usa o código de topo kitchen.validation_failed e detalha por campo
        // (o código específico kitchen.order.not_preparing fica na mensagem/campo, não em errors[].code).
        mockMvc.perform(post("/api/v1/kitchen/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\"}".formatted(orderId)))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("orderId"))
            .andExpect(jsonPath("$.errors[0].message", org.hamcrest.Matchers.containsString("preparo")));
    }

    @Test
    @DisplayName("Rejects a second ticket for the same order (one ticket per order)")
    void givenTicketAlreadyOpen_whenOpeningAgain_thenReturn409() throws Exception {
        String orderId = preparingOrder("dup");
        openTicketAndGetId(orderId);

        mockMvc.perform(post("/api/v1/kitchen/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\"}".formatted(orderId)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value("kitchen.ticket.already_exists"));
    }

    @Test
    @DisplayName("Keeps the product snapshot after the catalog changes")
    void givenOpenTicket_whenProductRenamed_thenSnapshotUnchanged() throws Exception {
        String[] customer = createCustomerWithAddress("Snap", "kit.snap@pizzify.com");
        String categoryId = createCategoryAndGetId("CatSnap");
        String productId = createProductAndGetId("Calabresa", categoryId, "39.90");
        String orderId = placeDeliveryOrderAndGetId(customer[0], customer[1], productId, 2);
        advanceOrder(orderId);
        String ticketId = openTicketAndGetId(orderId);

        mockMvc.perform(put("/api/v1/products/{id}", productId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(productPayload("Calabresa Especial", categoryId, "49.90")))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/kitchen/tickets/{id}", ticketId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].productName").value("Calabresa"));
    }

    @Test
    @DisplayName("Returns 404 for an inexistent ticket and for an order with no ticket")
    void givenMissing_whenGetting_thenReturn404() throws Exception {
        mockMvc.perform(get("/api/v1/kitchen/tickets/{id}", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value("kitchen.ticket.not_found"));

        mockMvc.perform(get("/api/v1/kitchen/tickets/by-order/{orderId}", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value("kitchen.ticket.not_found"));
    }

    @Test
    @DisplayName("Lists the queue ordered by arrival and filters by status")
    void givenTwoTickets_whenListingQueue_thenOrderedAndFiltered() throws Exception {
        String firstOrder = preparingOrder("q1");
        String firstTicket = openTicketAndGetId(firstOrder);
        String secondOrder = preparingOrder("q2");
        openTicketAndGetId(secondOrder);

        // Fila completa por ordem de chegada (mais antigas primeiro).
        mockMvc.perform(get("/api/v1/kitchen/tickets"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(2))
            .andExpect(jsonPath("$.content[0].orderId").value(firstOrder));

        // Ambas estão QUEUED.
        mockMvc.perform(get("/api/v1/kitchen/tickets").param("status", "QUEUED"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(2))
            .andExpect(jsonPath("$.content[*].status", everyItem(is("QUEUED"))));

        // Após iniciar a primeira, o filtro por estado separa as comandas.
        mockMvc.perform(post("/api/v1/kitchen/tickets/{id}/start", firstTicket)).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/kitchen/tickets").param("status", "IN_PROGRESS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].id").value(firstTicket));
        mockMvc.perform(get("/api/v1/kitchen/tickets").param("status", "QUEUED"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    /**
     * Roda <b>sem</b> a transação de teste ({@code NOT_SUPPORTED}): o avanço do pedido é disparado por
     * {@code @TransactionalEventListener(AFTER_COMMIT)} e corre em transação própria ({@code REQUIRES_NEW}),
     * então só acontece com commits reais, como em produção. Limpa os dados commitados no {@code finally}.
     */
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    @DisplayName("Drives the ticket through production and advances the order when it is ready")
    void givenTicket_whenStartedAndReady_thenOrderAdvances() throws Exception {
        try {
            String orderId = preparingOrder("prod");
            String ticketId = openTicketAndGetId(orderId);

            mockMvc.perform(post("/api/v1/kitchen/tickets/{id}/start", ticketId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.startedAt").exists());

            mockMvc.perform(post("/api/v1/kitchen/tickets/{id}/ready", ticketId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("READY"))
                .andExpect(jsonPath("$.readyAt").exists());

            // O sinal de pronta (após o commit) avançou o pedido (PREPARING -> OUT_FOR_DELIVERY para entrega).
            mockMvc.perform(get("/api/v1/orders/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OUT_FOR_DELIVERY"));
        } finally {
            cleanDatabase();
        }
    }

    @Test
    @DisplayName("Keeps READY even when the order can no longer advance (best-effort signal)")
    void givenOrderAlreadyTerminal_whenMarkingReady_thenTicketStaysReady() throws Exception {
        String orderId = preparingOrder("besteffort");
        String ticketId = openTicketAndGetId(orderId);
        mockMvc.perform(post("/api/v1/kitchen/tickets/{id}/start", ticketId)).andExpect(status().isOk());

        // Leva o PEDIDO ao estado terminal por fora (PREPARING -> OUT_FOR_DELIVERY -> DELIVERED).
        advanceOrder(orderId);
        advanceOrder(orderId);
        mockMvc.perform(get("/api/v1/orders/{id}", orderId))
            .andExpect(jsonPath("$.status").value("DELIVERED"));

        // Marcar pronta ainda sucede: o avanço recusado é best-effort e não reverte o READY.
        mockMvc.perform(post("/api/v1/kitchen/tickets/{id}/ready", ticketId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("READY"));

        mockMvc.perform(get("/api/v1/kitchen/tickets/{id}", ticketId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("READY"));
    }

    @Test
    @DisplayName("Cancels in the window and rejects cancelling a READY ticket")
    void givenTickets_whenCancelling_thenRespectWindow() throws Exception {
        String queuedOrder = preparingOrder("cancel1");
        String queuedTicket = openTicketAndGetId(queuedOrder);

        mockMvc.perform(post("/api/v1/kitchen/tickets/{id}/cancel", queuedTicket))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("CANCELLED"));

        String readyOrder = preparingOrder("cancel2");
        String readyTicket = openTicketAndGetId(readyOrder);
        mockMvc.perform(post("/api/v1/kitchen/tickets/{id}/start", readyTicket)).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/kitchen/tickets/{id}/ready", readyTicket)).andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/kitchen/tickets/{id}/cancel", readyTicket))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[*].code", hasItem("kitchen.cancel.not_allowed")));
    }
}
