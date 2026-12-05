package com.pizzify.order.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.pizzify.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("/api/v1/orders (integração)")
class OrderManagementIT extends AbstractIntegrationTest {

    // customerId + addressId do cliente recém-criado (o endereço vem no corpo da criação).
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

    private String deliveryOrderPayload(String customerId, String addressId, String productId, int quantity) {
        return """
            {"customerId":"%s","deliveryType":"DELIVERY","addressId":"%s","items":[{"productId":"%s","quantity":%d}]}
            """.formatted(customerId, addressId, productId, quantity);
    }

    private String pickupOrderPayload(String customerId, String productId, int quantity) {
        return """
            {"customerId":"%s","deliveryType":"PICKUP","items":[{"productId":"%s","quantity":%d}]}
            """.formatted(customerId, productId, quantity);
    }

    private String placeDeliveryOrderAndGetId(String customerId, String addressId, String productId, int quantity)
        throws Exception {
        String response = mockMvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(deliveryOrderPayload(customerId, addressId, productId, quantity)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    @Test
    @DisplayName("Registers a delivery order born RECEIVED with total and snapshots")
    void givenActiveCustomerAndProduct_whenPlacingDelivery_thenReturnCreated() throws Exception {
        String[] customer = createCustomerWithAddress("Maria Souza", "maria.delivery@pizzify.com");
        String categoryId = createCategoryAndGetId("Pizzas");
        String productId = createProductAndGetId("Margherita", categoryId, "39.90");

        mockMvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(deliveryOrderPayload(customer[0], customer[1], productId, 2)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.status").value("RECEIVED"))
            .andExpect(jsonPath("$.deliveryType").value("DELIVERY"))
            .andExpect(jsonPath("$.total").value(79.80))
            .andExpect(jsonPath("$.customerName").value("Maria Souza"))
            .andExpect(jsonPath("$.deliveryAddress.street").value("Rua das Flores"))
            .andExpect(jsonPath("$.items[0].productName").value("Margherita"))
            .andExpect(jsonPath("$.items[0].subtotal").value(79.80));
    }

    @Test
    @DisplayName("Registers a pickup order with no delivery address")
    void givenActiveCustomerAndProduct_whenPlacingPickup_thenAddressIsNull() throws Exception {
        String[] customer = createCustomerWithAddress("Joana Lima", "joana.pickup@pizzify.com");
        String categoryId = createCategoryAndGetId("Bebidas");
        String productId = createProductAndGetId("Guaraná", categoryId, "8.00");

        mockMvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(pickupOrderPayload(customer[0], productId, 1)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("RECEIVED"))
            .andExpect(jsonPath("$.deliveryType").value("PICKUP"))
            .andExpect(jsonPath("$.deliveryAddress").doesNotExist());
    }

    @Test
    @DisplayName("Keeps the product snapshot after the catalog changes")
    void givenPlacedOrder_whenProductChanges_thenOrderKeepsSnapshot() throws Exception {
        String[] customer = createCustomerWithAddress("Carlos Dias", "carlos.snap@pizzify.com");
        String categoryId = createCategoryAndGetId("PizzasSnap");
        String productId = createProductAndGetId("Calabresa", categoryId, "39.90");
        String orderId = placeDeliveryOrderAndGetId(customer[0], customer[1], productId, 2);

        // Altera o catálogo depois do pedido.
        mockMvc.perform(put("/api/v1/products/{id}", productId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(productPayload("Calabresa Especial", categoryId, "49.90")))
            .andExpect(status().isOk());

        // O pedido preserva nome e preço originais e o total.
        mockMvc.perform(get("/api/v1/orders/{id}", orderId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].productName").value("Calabresa"))
            .andExpect(jsonPath("$.items[0].unitPrice").value(39.90))
            .andExpect(jsonPath("$.total").value(79.80));
    }

    @Test
    @DisplayName("Returns 404 for an inexistent order")
    void givenMissingOrder_whenGetting_thenReturn404() throws Exception {
        mockMvc.perform(get("/api/v1/orders/{id}", java.util.UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value("order.not_found"));
    }

    @Test
    @DisplayName("Lists orders filtered by customer and by status")
    void givenOrdersOfTwoCustomers_whenListing_thenFilter() throws Exception {
        String[] alice = createCustomerWithAddress("Alice", "alice.list@pizzify.com");
        String[] bob = createCustomerWithAddress("Bob", "bob.list@pizzify.com");
        String categoryId = createCategoryAndGetId("PizzasList");
        String productId = createProductAndGetId("Portuguesa", categoryId, "45.00");
        placeDeliveryOrderAndGetId(alice[0], alice[1], productId, 1);
        placeDeliveryOrderAndGetId(bob[0], bob[1], productId, 1);

        mockMvc.perform(get("/api/v1/orders").param("customerId", alice[0]))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[*].customerId", everyItem(is(alice[0]))));

        mockMvc.perform(get("/api/v1/orders").param("status", "RECEIVED"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(2))
            .andExpect(jsonPath("$.content[*].status", everyItem(is("RECEIVED"))));
    }

    @Test
    @DisplayName("Advances a delivery order through its lifecycle and rejects advancing a terminal one")
    void givenDeliveryOrder_whenAdvancing_thenFollowLifecycle() throws Exception {
        String[] customer = createCustomerWithAddress("Rita", "rita.adv@pizzify.com");
        String categoryId = createCategoryAndGetId("PizzasAdv");
        String productId = createProductAndGetId("Mussarela", categoryId, "35.00");
        String orderId = placeDeliveryOrderAndGetId(customer[0], customer[1], productId, 1);

        mockMvc.perform(post("/api/v1/orders/{id}/advance", orderId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PREPARING"));
        mockMvc.perform(post("/api/v1/orders/{id}/advance", orderId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("OUT_FOR_DELIVERY"));
        mockMvc.perform(post("/api/v1/orders/{id}/advance", orderId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("DELIVERED"));

        mockMvc.perform(post("/api/v1/orders/{id}/advance", orderId))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[*].code", hasItem("order.transition.invalid")));
    }

    @Test
    @DisplayName("Advances a pickup order through READY_FOR_PICKUP")
    void givenPickupOrder_whenAdvancing_thenReadyForPickup() throws Exception {
        String[] customer = createCustomerWithAddress("Tiago", "tiago.adv@pizzify.com");
        String categoryId = createCategoryAndGetId("BebidasAdv");
        String productId = createProductAndGetId("Suco", categoryId, "10.00");
        String response = mockMvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(pickupOrderPayload(customer[0], productId, 1)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        String orderId = objectMapper.readTree(response).get("id").asText();

        mockMvc.perform(post("/api/v1/orders/{id}/advance", orderId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PREPARING"));
        mockMvc.perform(post("/api/v1/orders/{id}/advance", orderId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("READY_FOR_PICKUP"));
    }

    @Test
    @DisplayName("Cancels an order in the window and rejects cancelling after dispatch")
    void givenOrder_whenCancelling_thenRespectWindow() throws Exception {
        String[] customer = createCustomerWithAddress("Paula", "paula.cancel@pizzify.com");
        String categoryId = createCategoryAndGetId("PizzasCancel");
        String productId = createProductAndGetId("Quatro Queijos", categoryId, "52.00");
        String orderId = placeDeliveryOrderAndGetId(customer[0], customer[1], productId, 1);

        mockMvc.perform(post("/api/v1/orders/{id}/cancel", orderId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("CANCELLED"));

        // Outro pedido, despachado, não pode ser cancelado.
        String dispatched = placeDeliveryOrderAndGetId(customer[0], customer[1], productId, 1);
        mockMvc.perform(post("/api/v1/orders/{id}/advance", dispatched)).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/orders/{id}/advance", dispatched)).andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/orders/{id}/cancel", dispatched))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[*].code", hasItem("order.cancel.not_allowed")));
    }
}
