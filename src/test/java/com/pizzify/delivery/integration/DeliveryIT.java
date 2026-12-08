package com.pizzify.delivery.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.pizzify.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("/api/v1/deliveries + /api/v1/couriers (integração)")
class DeliveryIT extends AbstractIntegrationTest {

    // ----- pré-condições reais (001/004/005) -----------------------------------------------------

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

    private String createProductAndGetId(String name, String categoryId, String price) throws Exception {
        String body = """
            {"name":"%s","description":"descrição","categoryId":"%s","price":%s}
            """.formatted(name, categoryId, price);
        String response = mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    private String placeOrderAndGetId(String deliveryType, String customerId, String addressId, String productId)
        throws Exception {
        String addressJson = addressId == null ? "null" : "\"" + addressId + "\"";
        String body = """
            {"customerId":"%s","deliveryType":"%s","addressId":%s,"items":[{"productId":"%s","quantity":2}]}
            """.formatted(customerId, deliveryType, addressJson, productId);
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

    /** Registra um pedido de entrega e o leva até a fase de entrega (RECEIVED -> PREPARING -> OUT_FOR_DELIVERY). */
    private String outForDeliveryOrder(String suffix) throws Exception {
        String[] customer = createCustomerWithAddress("Cliente " + suffix, "del." + suffix + "@pizzify.com");
        String categoryId = createCategoryAndGetId("Cat" + suffix);
        String productId = createProductAndGetId("Margherita" + suffix, categoryId, "39.90");
        String orderId = placeOrderAndGetId("DELIVERY", customer[0], customer[1], productId);
        advanceOrder(orderId); // RECEIVED -> PREPARING
        advanceOrder(orderId); // PREPARING -> OUT_FOR_DELIVERY
        mockMvc.perform(get("/api/v1/orders/{id}", orderId))
            .andExpect(jsonPath("$.status").value("OUT_FOR_DELIVERY"));
        return orderId;
    }

    // ----- couriers ------------------------------------------------------------------------------

    private String createCourierAndGetId(String name) throws Exception {
        String response = mockMvc.perform(post("/api/v1/couriers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"%s\",\"phone\":\"11988887777\"}".formatted(name)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    private String registerDeliveryAndGetId(String orderId) throws Exception {
        String response = mockMvc.perform(post("/api/v1/deliveries")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\"}".formatted(orderId)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    // ----- tests ---------------------------------------------------------------------------------

    @Test
    @DisplayName("Registers an AWAITING_DISPATCH delivery copying the order address + contact snapshot")
    void givenOutForDeliveryOrder_whenRegistering_thenAwaitingDispatchWithSnapshot() throws Exception {
        String orderId = outForDeliveryOrder("reg");

        mockMvc.perform(post("/api/v1/deliveries")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\"}".formatted(orderId)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.orderId").value(orderId))
            .andExpect(jsonPath("$.status").value("AWAITING_DISPATCH"))
            .andExpect(jsonPath("$.courierId").doesNotExist())
            .andExpect(jsonPath("$.openedAt").exists())
            .andExpect(jsonPath("$.address.street").value("Rua das Flores"))
            .andExpect(jsonPath("$.contact.name").value("Cliente reg"));
    }

    @Test
    @DisplayName("Rejects registering when the order is not yet in the delivery phase (still RECEIVED)")
    void givenReceivedOrder_whenRegistering_thenReturn422() throws Exception {
        String[] customer = createCustomerWithAddress("Rec", "del.rec@pizzify.com");
        String categoryId = createCategoryAndGetId("CatRec");
        String productId = createProductAndGetId("MargheritaRec", categoryId, "39.90");
        String orderId = placeOrderAndGetId("DELIVERY", customer[0], customer[1], productId);

        mockMvc.perform(post("/api/v1/deliveries")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\"}".formatted(orderId)))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("orderId"))
            .andExpect(jsonPath("$.errors[0].message", org.hamcrest.Matchers.containsString("entrega")));
    }

    @Test
    @DisplayName("Rejects registering a pickup order (not a delivery order)")
    void givenPickupOrder_whenRegistering_thenReturn422() throws Exception {
        String[] customer = createCustomerWithAddress("Pick", "del.pick@pizzify.com");
        String categoryId = createCategoryAndGetId("CatPick");
        String productId = createProductAndGetId("MargheritaPick", categoryId, "39.90");
        String orderId = placeOrderAndGetId("PICKUP", customer[0], null, productId);

        mockMvc.perform(post("/api/v1/deliveries")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\"}".formatted(orderId)))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("orderId"));
    }

    @Test
    @DisplayName("Rejects a second delivery for the same order (one delivery per order)")
    void givenDeliveryAlreadyRegistered_whenRegisteringAgain_thenReturn409() throws Exception {
        String orderId = outForDeliveryOrder("dup");
        registerDeliveryAndGetId(orderId);

        mockMvc.perform(post("/api/v1/deliveries")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\"}".formatted(orderId)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value("delivery.already_exists"));
    }

    @Test
    @DisplayName("Manages couriers: register, get, list and deactivate")
    void couriersLifecycle() throws Exception {
        String courierId = createCourierAndGetId("João");

        mockMvc.perform(get("/api/v1/couriers/{id}", courierId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("João"))
            .andExpect(jsonPath("$.active").value(true));

        mockMvc.perform(get("/api/v1/couriers"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));

        mockMvc.perform(post("/api/v1/couriers/{id}/deactivate", courierId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    @DisplayName("Rejects dispatching with an inactive courier")
    void givenInactiveCourier_whenDispatching_thenReturn422() throws Exception {
        String orderId = outForDeliveryOrder("inact");
        String deliveryId = registerDeliveryAndGetId(orderId);
        String courierId = createCourierAndGetId("Inativo");
        mockMvc.perform(post("/api/v1/couriers/{id}/deactivate", courierId)).andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/deliveries/{id}/dispatch", deliveryId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"courierId\":\"%s\"}".formatted(courierId)))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("courierId"));
    }

    /**
     * Roda <b>sem</b> a transação de teste ({@code NOT_SUPPORTED}): o avanço do pedido é disparado por
     * {@code @TransactionalEventListener(AFTER_COMMIT)} e corre em transação própria ({@code REQUIRES_NEW}),
     * então só acontece com commits reais, como em produção. Limpa os dados commitados no {@code finally}.
     */
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    @DisplayName("Drives the delivery through dispatch and completion, advancing the order to DELIVERED")
    void givenDelivery_whenDispatchedAndDelivered_thenOrderAdvances() throws Exception {
        try {
            String orderId = outForDeliveryOrder("done");
            String deliveryId = registerDeliveryAndGetId(orderId);
            String courierId = createCourierAndGetId("Ativo");

            mockMvc.perform(post("/api/v1/deliveries/{id}/dispatch", deliveryId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"courierId\":\"%s\"}".formatted(courierId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EN_ROUTE"))
                .andExpect(jsonPath("$.courierId").value(courierId))
                .andExpect(jsonPath("$.dispatchedAt").exists());

            mockMvc.perform(post("/api/v1/deliveries/{id}/deliver", deliveryId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DELIVERED"))
                .andExpect(jsonPath("$.deliveredAt").exists());

            // O sinal de entrega concluída (após o commit) avançou o pedido (OUT_FOR_DELIVERY -> DELIVERED).
            mockMvc.perform(get("/api/v1/orders/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DELIVERED"));
        } finally {
            cleanDatabase();
        }
    }

    @Test
    @DisplayName("Fails an EN_ROUTE delivery and allows redispatch (FAILED -> EN_ROUTE)")
    void givenEnRouteDelivery_whenFailedThenRedispatched_thenEnRoute() throws Exception {
        String orderId = outForDeliveryOrder("retry");
        String deliveryId = registerDeliveryAndGetId(orderId);
        String firstCourier = createCourierAndGetId("Primeiro");

        mockMvc.perform(post("/api/v1/deliveries/{id}/dispatch", deliveryId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"courierId\":\"%s\"}".formatted(firstCourier)))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/deliveries/{id}/fail", deliveryId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"Cliente ausente\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("FAILED"))
            .andExpect(jsonPath("$.failureReason").value("Cliente ausente"));

        String secondCourier = createCourierAndGetId("Segundo");
        mockMvc.perform(post("/api/v1/deliveries/{id}/dispatch", deliveryId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"courierId\":\"%s\"}".formatted(secondCourier)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("EN_ROUTE"))
            .andExpect(jsonPath("$.courierId").value(secondCourier))
            .andExpect(jsonPath("$.failureReason").doesNotExist());
    }

    @Test
    @DisplayName("Returns 404 for an inexistent delivery and for an order with no delivery")
    void givenMissing_whenGetting_thenReturn404() throws Exception {
        mockMvc.perform(get("/api/v1/deliveries/{id}", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value("delivery.not_found"));

        mockMvc.perform(get("/api/v1/deliveries/by-order/{orderId}", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value("delivery.not_found"));
    }

    @Test
    @DisplayName("Lists deliveries filtering by status and by courier")
    void givenDeliveries_whenListing_thenFiltered() throws Exception {
        String orderId = outForDeliveryOrder("list");
        String deliveryId = registerDeliveryAndGetId(orderId);
        String courierId = createCourierAndGetId("Listado");
        mockMvc.perform(post("/api/v1/deliveries/{id}/dispatch", deliveryId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"courierId\":\"%s\"}".formatted(courierId)))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/deliveries").param("status", "EN_ROUTE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[*].status", org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is("EN_ROUTE"))));

        mockMvc.perform(get("/api/v1/deliveries").param("courierId", courierId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].id").value(deliveryId));
    }
}
