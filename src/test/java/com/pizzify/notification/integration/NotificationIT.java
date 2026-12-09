package com.pizzify.notification.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.pizzify.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integração do contexto {@code notification} (012) contra Postgres real (migração {@code V12}). Monta as
 * pré-condições pelos contextos 001/002/004/005 e exercita o envio/consulta/retentativa ponta a ponta,
 * provando o snapshot do destinatário (e-mail do cliente), a idempotência por {@code (pedido, evento,
 * canal)} e a ortogonalidade (o aviso não altera o pedido).
 */
@DisplayName("/api/v1/notifications (integração)")
class NotificationIT extends AbstractIntegrationTest {

    private String customerEmail(String suffix) {
        return "notif." + suffix + "@pizzify.com";
    }

    private String[] createCustomerWithAddress(String name, String email) throws Exception {
        String response = mockMvc.perform(post("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(customerPayload(name, email)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        JsonNode node = objectMapper.readTree(response);
        return new String[]{node.get("id").asText(), node.get("addresses").get(0).get("id").asText()};
    }

    private String createCategory(String name) throws Exception {
        String response = mockMvc.perform(post("/api/v1/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"%s\"}".formatted(name)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    private String createProduct(String name, String categoryId, String price) throws Exception {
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

    /** Pedido de entrega real nascido RECEIVED. */
    private String receivedOrder(String suffix) throws Exception {
        String[] customer = createCustomerWithAddress("Cliente " + suffix, customerEmail(suffix));
        String categoryId = createCategory("Pizzas " + suffix);
        String productId = createProduct("Margherita " + suffix, categoryId, "40.00");
        String body = """
            {"customerId":"%s","deliveryType":"DELIVERY","addressId":"%s","items":[{"productId":"%s","quantity":2}]}
            """.formatted(customer[0], customer[1], productId);
        String response = mockMvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    private String sendNotification(String orderId, String event, String channel) throws Exception {
        String response = mockMvc.perform(post("/api/v1/notifications")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\",\"event\":\"%s\",\"channel\":\"%s\"}".formatted(orderId, event, channel)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    // ----- tests ---------------------------------------------------------------------------------

    @Test
    @DisplayName("Sends an EMAIL notification -> 201 SENT with the customer's e-mail as recipient")
    void givenOrder_whenSendingEmail_thenSent() throws Exception {
        String orderId = receivedOrder("send");

        mockMvc.perform(post("/api/v1/notifications")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\",\"event\":\"ORDER_CONFIRMED\",\"channel\":\"EMAIL\"}".formatted(orderId)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.orderId").value(orderId))
            .andExpect(jsonPath("$.status").value("SENT"))
            .andExpect(jsonPath("$.channel").value("EMAIL"))
            .andExpect(jsonPath("$.event").value("ORDER_CONFIRMED"))
            .andExpect(jsonPath("$.attemptCount").value(1))
            .andExpect(jsonPath("$.recipientAddress").value(customerEmail("send")));

        // Ortogonalidade: o status do pedido NÃO muda ao enviar o aviso.
        mockMvc.perform(get("/api/v1/orders/{id}", orderId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("RECEIVED"));
    }

    @Test
    @DisplayName("Rejects a duplicate (order, event, channel) with 409")
    void givenNotificationSent_whenSendingAgain_thenConflict() throws Exception {
        String orderId = receivedOrder("dup");
        sendNotification(orderId, "ORDER_CONFIRMED", "EMAIL");

        mockMvc.perform(post("/api/v1/notifications")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\",\"event\":\"ORDER_CONFIRMED\",\"channel\":\"EMAIL\"}".formatted(orderId)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.type").value("/problems/notification/duplicate"));
    }

    @Test
    @DisplayName("Rejects sending for a non-existent order with 404")
    void givenMissingOrder_whenSending_thenNotFound() throws Exception {
        mockMvc.perform(post("/api/v1/notifications")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\",\"event\":\"ORDER_CONFIRMED\",\"channel\":\"EMAIL\"}".formatted(UUID.randomUUID())))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.type").value("/problems/notification/order-not-found"));
    }

    @Test
    @DisplayName("Retrying an already SENT notification returns 409; a missing one returns 404")
    void givenSentNotification_whenRetrying_thenConflict() throws Exception {
        String orderId = receivedOrder("retry");
        String id = sendNotification(orderId, "ORDER_CONFIRMED", "EMAIL"); // stub entrega: nasce SENT

        mockMvc.perform(post("/api/v1/notifications/{id}/retry", id))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.type").value("/problems/notification/already-sent"));

        mockMvc.perform(post("/api/v1/notifications/{id}/retry", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.type").value("/problems/notification/not-found"));
    }

    @Test
    @DisplayName("Gets by id, lists by order and filters by status")
    void givenNotification_whenQuerying_thenFound() throws Exception {
        String orderId = receivedOrder("query");
        String id = sendNotification(orderId, "ORDER_DELIVERED", "EMAIL");

        mockMvc.perform(get("/api/v1/notifications/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.event").value("ORDER_DELIVERED"));

        mockMvc.perform(get("/api/v1/notifications").param("orderId", orderId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].orderId").value(orderId));

        mockMvc.perform(get("/api/v1/notifications").param("status", "SENT"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[*].status", org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is("SENT"))));
    }
}
