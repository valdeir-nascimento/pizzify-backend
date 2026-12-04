package com.pizzify.product.integration;

import com.pizzify.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("/api/v1/products (integração)")
class ProductCatalogIT extends AbstractIntegrationTest {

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

    @Test
    @DisplayName("Creates a product under an active category, born AVAILABLE")
    void givenActiveCategory_whenCreatingProduct_thenReturnCreated() throws Exception {
        String categoryId = createCategoryAndGetId("Pizzas");

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(productPayload("Marguerita", categoryId, "39.90")))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.availability").value("AVAILABLE"))
            .andExpect(jsonPath("$.categoryId").value(categoryId))
            .andExpect(jsonPath("$.price").value(39.90));
    }

    @Test
    @DisplayName("Enforces case-insensitive name uniqueness per category with 409")
    void givenDuplicatedNameInCategory_whenCreatingProduct_thenReturnConflict() throws Exception {
        String categoryId = createCategoryAndGetId("Bebidas");
        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(productPayload("Coca-Cola", categoryId, "8.00")))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(productPayload("COCA-COLA", categoryId, "9.00")))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[*].code", hasItem("product.name.duplicated")));
    }

    @Test
    @DisplayName("Blocks associating a product to an inactive category with 422")
    void givenInactiveCategory_whenCreatingProduct_thenReturnUnprocessableEntity() throws Exception {
        String categoryId = createCategoryAndGetId("Sobremesas");
        mockMvc.perform(post("/api/v1/categories/{id}/deactivate", categoryId))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(productPayload("Pudim", categoryId, "12.00")))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[*].field", hasItem("categoryId")));
    }

    @Test
    @DisplayName("Lists only the products of the requested category")
    void givenProductsInTwoCategories_whenListingByCategory_thenReturnOnlyMatching() throws Exception {
        String pizzas = createCategoryAndGetId("PizzasFiltro");
        String bebidas = createCategoryAndGetId("BebidasFiltro");
        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(productPayload("Marguerita", pizzas, "39.90")))
            .andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(productPayload("Guaraná", bebidas, "7.50")))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/products").param("categoryId", pizzas))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[*].name", hasItem("Marguerita")))
            .andExpect(jsonPath("$.content[*].name", not(hasItem("Guaraná"))))
            .andExpect(jsonPath("$.content[*].categoryId", hasItem(pizzas)));
    }

    @Test
    @DisplayName("Lists only the products matching the requested availability")
    void givenAvailableProduct_whenListingByAvailability_thenDiscriminate() throws Exception {
        String categoryId = createCategoryAndGetId("DisponibilidadeFiltro");
        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(productPayload("Calabresa", categoryId, "42.00")))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/products").param("availability", "AVAILABLE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[*].name", hasItem("Calabresa")));

        mockMvc.perform(get("/api/v1/products").param("availability", "UNAVAILABLE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    @DisplayName("Persists updated fields and reclassifies the product to another active category")
    void givenActiveTargetCategory_whenUpdatingProduct_thenPersistChanges() throws Exception {
        String origem = createCategoryAndGetId("CategoriaOrigem");
        String destino = createCategoryAndGetId("CategoriaDestino");
        String productId = createProductAndGetId("Quatro Queijos", origem, "50.00");

        mockMvc.perform(put("/api/v1/products/{id}", productId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(productPayload("Quatro Queijos Especial", destino, "55.00")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Quatro Queijos Especial"))
            .andExpect(jsonPath("$.categoryId").value(destino))
            .andExpect(jsonPath("$.price").value(55.00));

        mockMvc.perform(get("/api/v1/products/{id}", productId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Quatro Queijos Especial"))
            .andExpect(jsonPath("$.categoryId").value(destino))
            .andExpect(jsonPath("$.price").value(55.00));
    }

    @Test
    @DisplayName("Rejects updating to a name already used by another product in the same category with 409")
    void givenNameTakenByOther_whenUpdatingProduct_thenReturnConflict() throws Exception {
        String categoryId = createCategoryAndGetId("CategoriaUnicidade");
        createProductAndGetId("Produto A", categoryId, "20.00");
        String produtoB = createProductAndGetId("Produto B", categoryId, "25.00");

        mockMvc.perform(put("/api/v1/products/{id}", produtoB)
                .contentType(MediaType.APPLICATION_JSON)
                .content(productPayload("Produto A", categoryId, "25.00")))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[*].code", hasItem("product.name.duplicated")));
    }

    @Test
    @DisplayName("Deactivate→reactivate cycle is persisted and reflected by the availability filter")
    void givenProduct_whenDeactivatingAndReactivating_thenPersistAndReflectInFilter() throws Exception {
        String categoryId = createCategoryAndGetId("CategoriaCiclo");
        String productId = createProductAndGetId("Portuguesa", categoryId, "48.00");

        mockMvc.perform(post("/api/v1/products/{id}/deactivate", productId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.availability").value("UNAVAILABLE"));

        mockMvc.perform(get("/api/v1/products/{id}", productId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.availability").value("UNAVAILABLE"));

        mockMvc.perform(get("/api/v1/products").param("availability", "UNAVAILABLE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[*].name", hasItem("Portuguesa")));
        mockMvc.perform(get("/api/v1/products").param("availability", "AVAILABLE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[*].name", not(hasItem("Portuguesa"))));

        mockMvc.perform(post("/api/v1/products/{id}/reactivate", productId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.availability").value("AVAILABLE"));

        mockMvc.perform(get("/api/v1/products").param("availability", "AVAILABLE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[*].name", hasItem("Portuguesa")));
    }

    @Test
    @DisplayName("Rejects deactivating an already unavailable product with 409")
    void givenAlreadyUnavailableProduct_whenDeactivatingAgain_thenReturnConflict() throws Exception {
        String categoryId = createCategoryAndGetId("CategoriaRepetida");
        String productId = createProductAndGetId("Frango com Catupiry", categoryId, "46.00");

        mockMvc.perform(post("/api/v1/products/{id}/deactivate", productId))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/products/{id}/deactivate", productId))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[*].code", hasItem("product.already_unavailable")));
    }
}
