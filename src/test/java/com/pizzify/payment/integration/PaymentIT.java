package com.pizzify.payment.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.pizzify.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.hamcrest.Matchers.closeTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integração do contexto {@code payment} (010) contra Postgres real (migração {@code V10}). Monta as
 * pré-condições pelos contextos 001/002/004/005 (e, opcional, cupom via 007) e exercita o ciclo do
 * pagamento ponta a ponta, provando a <b>ortogonalidade</b> (o pagamento não altera o status do pedido) e
 * a <b>imutabilidade do snapshot</b> (mudança posterior no cupom não altera o {@code amount}).
 */
@DisplayName("/api/v1/payments (integração)")
class PaymentIT extends AbstractIntegrationTest {

    // ----- pré-condições reais (001/002/004/005/007) ---------------------------------------------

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

    /** Pedido de entrega nascido RECEIVED com total 80.00 (produto 40.00 × 2). */
    private String receivedOrderWithTotal80(String suffix) throws Exception {
        String[] customer = createCustomerWithAddress("Cliente " + suffix, "pay." + suffix + "@pizzify.com");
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

    private void createPizza10Coupon() throws Exception {
        mockMvc.perform(post("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"code":"PIZZA10","description":"cupom","discountType":"PERCENTAGE","discountValue":10,
                     "validFrom":"2026-12-01T00:00:00Z","validUntil":"2027-01-31T23:59:59Z",
                     "minimumOrderTotal":50.00,"usageLimit":100}
                    """))
            .andExpect(status().isCreated());
    }

    private void applyCoupon(String orderId) throws Exception {
        mockMvc.perform(post("/api/v1/coupons/apply")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"PIZZA10\",\"orderId\":\"%s\"}".formatted(orderId)))
            .andExpect(status().isOk());
    }

    private String registerPaymentAndGetId(String orderId, String method) throws Exception {
        String response = mockMvc.perform(post("/api/v1/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\",\"method\":\"%s\"}".formatted(orderId, method)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    // ----- tests ---------------------------------------------------------------------------------

    @Test
    @DisplayName("Registers a PENDING payment with amount = order total (no coupon)")
    void givenOrder_whenRegistering_thenPendingWithTotal() throws Exception {
        String orderId = receivedOrderWithTotal80("reg");

        mockMvc.perform(post("/api/v1/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\",\"method\":\"PIX\"}".formatted(orderId)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.orderId").value(orderId))
            .andExpect(jsonPath("$.status").value("PENDING"))
            .andExpect(jsonPath("$.method").value("PIX"))
            .andExpect(jsonPath("$.amount").value(closeTo(80.00, 0.001)))
            .andExpect(jsonPath("$.registeredAt").exists());
    }

    @Test
    @DisplayName("Registers with amount = total - coupon discount (net)")
    void givenOrderWithCoupon_whenRegistering_thenNetAmount() throws Exception {
        createPizza10Coupon();
        String orderId = receivedOrderWithTotal80("net");
        applyCoupon(orderId);

        mockMvc.perform(post("/api/v1/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\",\"method\":\"CARD\"}".formatted(orderId)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.amount").value(closeTo(72.00, 0.001)));
    }

    @Test
    @DisplayName("Keeps the snapshot immutable: a coupon applied AFTER the payment does not change the amount")
    void givenPaymentThenCouponApplied_whenGetting_thenAmountUnchanged() throws Exception {
        createPizza10Coupon();
        String orderId = receivedOrderWithTotal80("snap");
        String paymentId = registerPaymentAndGetId(orderId, "PIX"); // amount = 80.00

        applyCoupon(orderId); // desconto aplicado DEPOIS do registro

        mockMvc.perform(get("/api/v1/payments/{id}", paymentId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.amount").value(closeTo(80.00, 0.001)));
    }

    @Test
    @DisplayName("Rejects registering for a non-existent order with 422 (field orderId)")
    void givenMissingOrder_whenRegistering_thenReturn422() throws Exception {
        mockMvc.perform(post("/api/v1/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\",\"method\":\"PIX\"}".formatted(UUID.randomUUID())))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("orderId"));
    }

    @Test
    @DisplayName("Rejects a second payment for the same order with 409 (one payment per order)")
    void givenPaymentAlreadyRegistered_whenRegisteringAgain_thenReturn409() throws Exception {
        String orderId = receivedOrderWithTotal80("dup");
        registerPaymentAndGetId(orderId, "PIX");

        mockMvc.perform(post("/api/v1/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\",\"method\":\"CASH\"}".formatted(orderId)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.type").value("/problems/payment/already-exists"));
    }

    @Test
    @DisplayName("Confirms the payment without touching the order (orthogonality); by-order answers PAID")
    void givenPending_whenConfirming_thenPaidAndOrderUnchanged() throws Exception {
        String orderId = receivedOrderWithTotal80("confirm");
        String paymentId = registerPaymentAndGetId(orderId, "PIX");

        mockMvc.perform(post("/api/v1/payments/{id}/confirm", paymentId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PAID"))
            .andExpect(jsonPath("$.paidAt").exists());

        // Ortogonalidade (FR-017/SC-006): o status do pedido NÃO muda ao confirmar o pagamento.
        mockMvc.perform(get("/api/v1/orders/{id}", orderId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("RECEIVED"));

        // "O pedido está pago?" respondido pelo payment, sem tocar o order.
        mockMvc.perform(get("/api/v1/payments/by-order/{orderId}", orderId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PAID"));
    }

    @Test
    @DisplayName("Fails, retries (same record) and confirms the payment")
    void givenPending_whenFailedThenRetriedThenConfirmed_thenPaid() throws Exception {
        String orderId = receivedOrderWithTotal80("retry");
        String paymentId = registerPaymentAndGetId(orderId, "CARD");

        mockMvc.perform(post("/api/v1/payments/{id}/fail", paymentId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"Cartão recusado\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("FAILED"))
            .andExpect(jsonPath("$.failureReason").value("Cartão recusado"));

        mockMvc.perform(post("/api/v1/payments/{id}/retry", paymentId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PENDING"))
            .andExpect(jsonPath("$.failureReason").doesNotExist());

        mockMvc.perform(post("/api/v1/payments/{id}/confirm", paymentId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PAID"));
    }

    @Test
    @DisplayName("Refunds a paid payment; rejects refunding a non-paid one and operating a terminal one")
    void givenPaid_whenRefunding_thenRefundedAndTerminal() throws Exception {
        String orderId = receivedOrderWithTotal80("refund");
        String paymentId = registerPaymentAndGetId(orderId, "PIX");

        // Estornar sem estar pago → 409.
        mockMvc.perform(post("/api/v1/payments/{id}/refund", paymentId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"x\"}"))
            .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/payments/{id}/confirm", paymentId)).andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/payments/{id}/refund", paymentId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"Pedido cancelado\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("REFUNDED"))
            .andExpect(jsonPath("$.refundReason").value("Pedido cancelado"));

        // Operar um pagamento terminal (REFUNDED) → 409.
        mockMvc.perform(post("/api/v1/payments/{id}/confirm", paymentId))
            .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Returns 404 for a non-existent payment by id and for an order with no payment")
    void givenMissing_whenGetting_thenReturn404() throws Exception {
        mockMvc.perform(get("/api/v1/payments/{id}", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.type").value("/problems/payment/not-found"));

        mockMvc.perform(get("/api/v1/payments/by-order/{orderId}", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.type").value("/problems/payment/not-found"));
    }

    @Test
    @DisplayName("Lists payments filtering by status and by method")
    void givenPayments_whenListing_thenFiltered() throws Exception {
        String orderId = receivedOrderWithTotal80("list");
        registerPaymentAndGetId(orderId, "PIX");

        mockMvc.perform(get("/api/v1/payments").param("status", "PENDING").param("method", "PIX"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[*].status", org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is("PENDING"))))
            .andExpect(jsonPath("$.content[*].method", org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is("PIX"))));

        mockMvc.perform(get("/api/v1/payments").param("method", "CASH"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[*].method", org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is("CASH"))));
    }
}
