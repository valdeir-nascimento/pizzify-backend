package com.pizzify.promotion.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.pizzify.promotion.infrastructure.persistence.entity.CouponApplicationJpaEntity;
import com.pizzify.promotion.infrastructure.persistence.repository.CouponApplicationJpaRepository;
import com.pizzify.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("/api/v1/coupons (integração)")
class CouponDiscountIT extends AbstractIntegrationTest {

    @Autowired
    CouponApplicationJpaRepository couponApplications;

    private String createCouponPayload(String code, String discountType, String discountValue,
                                        String validFrom, String validUntil, String minimum, Integer usageLimit) {
        return """
            {"code":"%s","description":"cupom de teste","discountType":"%s","discountValue":%s,
             "validFrom":"%s","validUntil":"%s","minimumOrderTotal":%s,"usageLimit":%s}
            """.formatted(code, discountType, discountValue, validFrom, validUntil, minimum, usageLimit);
    }

    private String validCoupon(String code) {
        return createCouponPayload(code, "PERCENTAGE", "10",
            "2026-12-01T00:00:00Z", "2027-01-31T23:59:59Z", "50.00", 100);
    }

    @Test
    @DisplayName("Creates a coupon with a normalized code, active and with usage 0")
    void givenValidCoupon_whenCreating_thenReturnCreatedNormalized() throws Exception {
        mockMvc.perform(post("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validCoupon("pizza10 ")))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.code").value("PIZZA10"))
            .andExpect(jsonPath("$.active").value(true))
            .andExpect(jsonPath("$.usageCount").value(0))
            .andExpect(jsonPath("$.discountType").value("PERCENTAGE"));
    }

    @Test
    @DisplayName("Rejects a duplicated code with 409")
    void givenExistingCode_whenRecreating_thenReturn409() throws Exception {
        mockMvc.perform(post("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validCoupon("VERAO20")))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validCoupon("VERAO20")))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.type").value("/problems/promotion/coupon-code-already-exists"));
    }

    @Test
    @DisplayName("Rejects an invalid coupon with 422 (all errors at once)")
    void givenInvalidCoupon_whenCreating_thenReturn422() throws Exception {
        String invalid = createCouponPayload("BAD", "PERCENTAGE", "0",
            "2027-01-31T23:59:59Z", "2026-12-01T00:00:00Z", "0.00", 0);

        mockMvc.perform(post("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalid))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.type").value("/problems/promotion/validation-failed"));
    }

    // ---------------------------------------------------------------------------------------------
    // US2 — aplicação a um pedido (monta as pré-condições pelos contextos 001/002/004/005)
    // ---------------------------------------------------------------------------------------------

    private void createCoupon(String code) throws Exception {
        mockMvc.perform(post("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validCoupon(code)))
            .andExpect(status().isCreated());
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

    // Pedido de entrega nascido RECEIVED com total 80.00 (produto 40.00 × 2).
    private String receivedOrderWithTotal80(String suffix) throws Exception {
        String[] customer = createCustomerWithAddress("Cliente " + suffix, "cupom." + suffix + "@pizzify.com");
        String categoryId = createCategory("Pizzas " + suffix);
        String productId = createProduct("Margherita " + suffix, categoryId, "40.00");
        return placeOrder(customer[0], customer[1], productId, 2);
    }

    private String placeOrder(String customerId, String addressId, String productId, int quantity) throws Exception {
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

    private String applyBody(String code, String orderId) {
        return """
            {"code":"%s","orderId":"%s"}
            """.formatted(code, orderId);
    }

    @Test
    @DisplayName("Applies a coupon to a RECEIVED order and leaves the order unchanged (FR-016)")
    void givenReceivedOrder_whenApplying_thenDiscountAndOrderUnchanged() throws Exception {
        createCoupon("PIZZA10");
        String orderId = receivedOrderWithTotal80("apply");

        mockMvc.perform(post("/api/v1/coupons/apply")
                .contentType(MediaType.APPLICATION_JSON)
                .content(applyBody("PIZZA10", orderId)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.couponCode").value("PIZZA10"))
            .andExpect(jsonPath("$.orderTotal").value(80.00))
            .andExpect(jsonPath("$.discountAmount").value(8.00))
            .andExpect(jsonPath("$.finalTotal").value(72.00));

        // FR-016: a aplicação não muta o pedido (total e status inalterados).
        mockMvc.perform(get("/api/v1/orders/{id}", orderId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(80.00))
            .andExpect(jsonPath("$.status").value("RECEIVED"));
    }

    @Test
    @DisplayName("Rejects a second application to the same order with 409 (SC-005)")
    void givenAlreadyApplied_whenApplyingAgain_thenReturn409() throws Exception {
        createCoupon("PIZZA10");
        String orderId = receivedOrderWithTotal80("dup");

        mockMvc.perform(post("/api/v1/coupons/apply")
                .contentType(MediaType.APPLICATION_JSON)
                .content(applyBody("PIZZA10", orderId)))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/coupons/apply")
                .contentType(MediaType.APPLICATION_JSON)
                .content(applyBody("PIZZA10", orderId)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.type").value("/problems/promotion/coupon-application-duplicate"));
    }

    @Test
    @DisplayName("Rejects applying to an order that is not RECEIVED with 409")
    void givenOrderNotReceived_whenApplying_thenReturn409() throws Exception {
        createCoupon("PIZZA10");
        String orderId = receivedOrderWithTotal80("adv");

        // Avança o pedido para PREPARING.
        mockMvc.perform(post("/api/v1/orders/{id}/advance", orderId)).andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/coupons/apply")
                .contentType(MediaType.APPLICATION_JSON)
                .content(applyBody("PIZZA10", orderId)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.type").value("/problems/promotion/order-not-received"));
    }

    @Test
    @DisplayName("Returns 404 when applying a coupon to a non-existent order")
    void givenMissingOrder_whenApplying_thenReturn404() throws Exception {
        createCoupon("PIZZA10");

        mockMvc.perform(post("/api/v1/coupons/apply")
                .contentType(MediaType.APPLICATION_JSON)
                .content(applyBody("PIZZA10", java.util.UUID.randomUUID().toString())))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.type").value("/problems/promotion/order-not-found"));
    }

    // ---------------------------------------------------------------------------------------------
    // US3 — consultar por código e listar com filtros de estado/vigência
    // ---------------------------------------------------------------------------------------------

    // Cria um cupom ativo com a janela de validade informada (vigência futura/corrente/expirada).
    private void createCouponWithWindow(String code, String validFrom, String validUntil) throws Exception {
        mockMvc.perform(post("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createCouponPayload(code, "PERCENTAGE", "10", validFrom, validUntil, "50.00", 100)))
            .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Looks up by code (normalized) and lists filtered by state/validity (SC-010)")
    void givenCouponsInDistinctValidities_whenQuerying_thenFilteredAndFound() throws Exception {
        // Hoje é 2026-12-05: janelas escolhidas para cair em cada faixa de vigência.
        createCouponWithWindow("CURRENT10", "2026-12-01T00:00:00Z", "2027-01-31T23:59:59Z"); // vigente
        createCouponWithWindow("FUTURE10", "2027-06-01T00:00:00Z", "2027-07-01T00:00:00Z");   // futuro
        createCouponWithWindow("EXPIRED10", "2026-01-01T00:00:00Z", "2026-02-01T00:00:00Z");  // expirado

        // getByCode normaliza o código ("current10 " → "CURRENT10") e encontra.
        mockMvc.perform(get("/api/v1/coupons/by-code/{code}", "current10 "))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("CURRENT10"));

        // getByCode de código inexistente → 404.
        mockMvc.perform(get("/api/v1/coupons/by-code/{code}", "NAOEXISTE"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.type").value("/problems/promotion/coupon-not-found"));

        // validity=CURRENT → só o vigente.
        mockMvc.perform(get("/api/v1/coupons").param("validity", "CURRENT"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[*].code", hasItem("CURRENT10")))
            .andExpect(jsonPath("$.content[*].code", not(hasItem("FUTURE10"))))
            .andExpect(jsonPath("$.content[*].code", not(hasItem("EXPIRED10"))));

        // validity=FUTURE → só o futuro.
        mockMvc.perform(get("/api/v1/coupons").param("validity", "FUTURE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[*].code", hasItem("FUTURE10")))
            .andExpect(jsonPath("$.content[*].code", not(hasItem("CURRENT10"))));

        // validity=EXPIRED → só o expirado.
        mockMvc.perform(get("/api/v1/coupons").param("validity", "EXPIRED"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[*].code", hasItem("EXPIRED10")))
            .andExpect(jsonPath("$.content[*].code", not(hasItem("CURRENT10"))));

        // state=ACTIVE combinado com validity=CURRENT → o vigente ativo.
        mockMvc.perform(get("/api/v1/coupons").param("state", "ACTIVE").param("validity", "CURRENT"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[*].code", hasItem("CURRENT10")));
    }

    // ---------------------------------------------------------------------------------------------
    // US4 — atualizar e desativar
    // ---------------------------------------------------------------------------------------------

    // Corpo de atualização (sem `code` — imutável): altera os campos editáveis.
    private String updatePayload(String discountType, String discountValue, String minimum, Integer usageLimit) {
        return """
            {"description":"atualizado","discountType":"%s","discountValue":%s,
             "validFrom":"2026-12-01T00:00:00Z","validUntil":"2027-01-31T23:59:59Z",
             "minimumOrderTotal":%s,"usageLimit":%s}
            """.formatted(discountType, discountValue, minimum, usageLimit);
    }

    private String couponIdByCode(String code) throws Exception {
        String response = mockMvc.perform(get("/api/v1/coupons/by-code/{code}", code))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    @Test
    @DisplayName("Updating keeps code/active and leaves a prior application snapshot untouched (FR-017)")
    void givenAppliedCoupon_whenUpdating_thenCodeActiveKeptAndSnapshotUnchanged() throws Exception {
        createCoupon("PIZZA10"); // 10%
        String couponId = couponIdByCode("PIZZA10");
        String orderId = receivedOrderWithTotal80("fr017");

        // Aplica (10% sobre 80 → desconto 8, final 72) e registra o snapshot.
        mockMvc.perform(post("/api/v1/coupons/apply")
                .contentType(MediaType.APPLICATION_JSON)
                .content(applyBody("PIZZA10", orderId)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.discountAmount").value(8.00))
            .andExpect(jsonPath("$.finalTotal").value(72.00));

        // Atualiza o cupom para 20%: mantém code/active, altera os editáveis.
        mockMvc.perform(put("/api/v1/coupons/{id}", couponId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(updatePayload("PERCENTAGE", "20", "50.00", 100)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("PIZZA10"))
            .andExpect(jsonPath("$.active").value(true))
            .andExpect(jsonPath("$.description").value("atualizado"));

        // FR-017: a aplicação registrada permanece com os valores originais (10% → 8/72).
        List<CouponApplicationJpaEntity> applications = couponApplications.findAll();
        assertThat(applications).hasSize(1);
        CouponApplicationJpaEntity application = applications.getFirst();
        assertThat(application.getOrderTotal()).isEqualByComparingTo("80.00");
        assertThat(application.getDiscountAmount()).isEqualByComparingTo("8.00");
        assertThat(application.getFinalTotal()).isEqualByComparingTo("72.00");
    }

    @Test
    @DisplayName("Deactivating blocks a later application (422) and a second deactivation returns 409")
    void givenActiveCoupon_whenDeactivatingThenApplyingAndDeactivatingAgain_thenRefused() throws Exception {
        createCoupon("PIZZA10");
        String couponId = couponIdByCode("PIZZA10");
        String orderId = receivedOrderWithTotal80("deact");

        // Desativa (definitivo).
        mockMvc.perform(post("/api/v1/coupons/{id}/deactivate", couponId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.active").value(false));

        // Aplicar cupom inativo → 422 (recusa de elegibilidade colapsa no topo validation_failed;
        // a razão específica "inativo" vai na mensagem).
        mockMvc.perform(post("/api/v1/coupons/apply")
                .contentType(MediaType.APPLICATION_JSON)
                .content(applyBody("PIZZA10", orderId)))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.type").value("/problems/promotion/validation-failed"))
            .andExpect(jsonPath("$.errors[0].message", containsString("inativo")));

        // Desativar de novo → 409 promotion.coupon.already_inactive.
        mockMvc.perform(post("/api/v1/coupons/{id}/deactivate", couponId))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.type").value("/problems/promotion/coupon-already-inactive"));
    }

    @Test
    @DisplayName("Updating a non-existent coupon returns 404")
    void givenMissingCoupon_whenUpdating_thenReturn404() throws Exception {
        mockMvc.perform(put("/api/v1/coupons/{id}", java.util.UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content(updatePayload("PERCENTAGE", "15", "50.00", 100)))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.type").value("/problems/promotion/coupon-not-found"));
    }
}
