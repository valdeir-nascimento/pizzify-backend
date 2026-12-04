package com.pizzify.product.integration;

import com.pizzify.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("/api/v1/categories (integração)")
class CategoryIT extends AbstractIntegrationTest {

    @Autowired
    JdbcTemplate jdbcTemplate;

    private String categoryPayload(String name) {
        return "{\"name\":\"%s\"}".formatted(name);
    }

    private String createCategoryAndGetId(String name) throws Exception {
        String response = mockMvc.perform(post("/api/v1/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(categoryPayload(name)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    private void insertCategoryRow(UUID id, String name, String status) {
        Instant now = Instant.now();
        jdbcTemplate.update(
            "INSERT INTO category (id, name, status, created_at, updated_at, version) VALUES (?, ?, ?, ?, ?, ?)",
            id, name, status, java.sql.Timestamp.from(now), java.sql.Timestamp.from(now), 0L);
    }

    private void insertProductInCategory(UUID categoryId, String name) {
        Instant now = Instant.now();
        jdbcTemplate.update(
            "INSERT INTO product (id, name, description, price, category_id, availability, created_at, updated_at, version) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
            UUID.randomUUID(), name, null, new BigDecimal("39.90"), categoryId,
            "AVAILABLE", java.sql.Timestamp.from(now), java.sql.Timestamp.from(now), 0L);
    }

    @Test
    @DisplayName("Creates a category and fetches it back, born ACTIVE")
    void givenValidPayload_whenCreating_thenPersistedAndFetchable() throws Exception {
        String id = createCategoryAndGetId("Pizzas");

        mockMvc.perform(get("/api/v1/categories/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Pizzas"))
            .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("Enforces case-insensitive name uniqueness with 409")
    void givenDuplicatedNameIgnoringCase_whenCreating_thenReturnConflict() throws Exception {
        createCategoryAndGetId("Pizzas");

        mockMvc.perform(post("/api/v1/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(categoryPayload("PIZZAS")))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[*].code", hasItem("category.name.duplicated")));
    }

    @Test
    @DisplayName("Deactivates a category without products")
    void givenCategoryWithoutProducts_whenDeactivating_thenStatusInactive() throws Exception {
        String id = createCategoryAndGetId("Sobremesas");

        mockMvc.perform(post("/api/v1/categories/{id}/deactivate", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("INACTIVE"));
    }

    @Test
    @DisplayName("Blocks deactivation with 409 when the category has products")
    void givenCategoryWithProducts_whenDeactivating_thenReturnConflict() throws Exception {
        // Inserimos categoria e produto via JDBC puro (mesma transação do teste): assim a linha da
        // categoria já está no banco para a FK do produto, sem depender do flush do JPA — e sem o
        // agregado Produto da US2, preservando a independência da US1.
        UUID categoryId = UUID.randomUUID();
        insertCategoryRow(categoryId, "Bebidas", "ACTIVE");
        insertProductInCategory(categoryId, "Coca-Cola Lata");

        mockMvc.perform(post("/api/v1/categories/{id}/deactivate", categoryId))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[*].code", hasItem("category.has_products")));
    }

    @Test
    @DisplayName("Updates the category name")
    void givenExistingCategory_whenUpdating_thenNameChanged() throws Exception {
        String id = createCategoryAndGetId("Massas");

        mockMvc.perform(put("/api/v1/categories/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(categoryPayload("Massas Frescas")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Massas Frescas"));
    }
}
