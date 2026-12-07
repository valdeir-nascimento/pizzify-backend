package com.pizzify.reporting.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.pizzify.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integração dos relatórios (008): monta dados reais pelos endpoints dos contextos-fonte
 * (customer/product/order/promotion/kitchen) e valida os quatro relatórios lidos pela fronteira.
 */
@DisplayName("/api/v1/reports (integração)")
class ReportingIT extends AbstractIntegrationTest {

    // Janela ampla que cobre o "agora" dos dados criados no teste (ambos os limites inclusivos).
    private static final String FROM = "2020-01-01T00:00:00Z";
    private static final String TO = "2999-12-31T23:59:59Z";

    // ---------------------------------------------------------------------------------------------
    // Helpers de montagem (pelos endpoints reais)
    // ---------------------------------------------------------------------------------------------

    private String createCoupon(String code) throws Exception {
        String body = """
            {"code":"%s","description":"cupom de teste","discountType":"PERCENTAGE","discountValue":10,
             "validFrom":"2020-01-01T00:00:00Z","validUntil":"2999-12-31T23:59:59Z",
             "minimumOrderTotal":10.00,"usageLimit":1000}
            """.formatted(code);
        String response = mockMvc.perform(post("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    private String[] createCustomerWithAddress(String suffix) throws Exception {
        String response = mockMvc.perform(post("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(customerPayload("Cliente " + suffix, "report." + suffix + "@pizzify.com")))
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
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    private String placeOrder(String productName, String price, int quantity, String suffix) throws Exception {
        String[] customer = createCustomerWithAddress(suffix);
        String categoryId = createCategory("Cat " + suffix);
        String productId = createProduct(productName, categoryId, price);
        String body = """
            {"customerId":"%s","deliveryType":"DELIVERY","addressId":"%s","items":[{"productId":"%s","quantity":%d}]}
            """.formatted(customer[0], customer[1], productId, quantity);
        String response = mockMvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    private void applyCoupon(String code, String orderId) throws Exception {
        mockMvc.perform(post("/api/v1/coupons/apply")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"code":"%s","orderId":"%s"}
                    """.formatted(code, orderId)))
            .andExpect(status().isOk());
    }

    // ---------------------------------------------------------------------------------------------
    // US1/US2/US3 — vendas, produtos e cupons sobre um pedido com cupom aplicado
    // ---------------------------------------------------------------------------------------------

    @Test
    @DisplayName("Sales report returns net revenue (gross minus applied coupon discounts)")
    void givenOrderWithCoupon_whenGettingSales_thenNetRevenue() throws Exception {
        createCoupon("PIZZA10");
        String orderId = placeOrder("Margherita", "40.00", 2, "sales"); // total 80.00
        applyCoupon("PIZZA10", orderId); // 10% → desconto 8.00

        mockMvc.perform(get("/api/v1/reports/sales").param("from", FROM).param("to", TO))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.grossRevenue").value(80.00))
            .andExpect(jsonPath("$.totalDiscount").value(8.00))
            .andExpect(jsonPath("$.netRevenue").value(72.00))
            .andExpect(jsonPath("$.orderCount").value(1))
            .andExpect(jsonPath("$.averageTicket").value(72.00));
    }

    @Test
    @DisplayName("Top products aggregates quantity and revenue from the order items")
    void givenOrder_whenGettingTopProducts_thenAggregates() throws Exception {
        placeOrder("Margherita", "40.00", 2, "top"); // qty 2, revenue 80.00

        mockMvc.perform(get("/api/v1/reports/top-products")
                .param("from", FROM).param("to", TO).param("sortBy", "quantity"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].productName").value("Margherita"))
            .andExpect(jsonPath("$.items[0].totalQuantity").value(2))
            .andExpect(jsonPath("$.items[0].totalRevenue").value(80.00));
    }

    @Test
    @DisplayName("Coupon usage report counts applications and totals the discount per code")
    void givenAppliedCoupon_whenGettingCouponUsage_thenReports() throws Exception {
        createCoupon("PIZZA10");
        String orderId = placeOrder("Margherita", "40.00", 2, "coupon");
        applyCoupon("PIZZA10", orderId);

        mockMvc.perform(get("/api/v1/reports/coupon-usage").param("from", FROM).param("to", TO))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.ordersWithCoupon").value(1))
            .andExpect(jsonPath("$.totalDiscount").value(8.00))
            .andExpect(jsonPath("$.byCoupon[0].couponCode").value("PIZZA10"))
            .andExpect(jsonPath("$.byCoupon[0].uses").value(1))
            .andExpect(jsonPath("$.byCoupon[0].totalDiscount").value(8.00));
    }

    @Test
    @DisplayName("Sales report excludes cancelled orders from revenue and count")
    void givenCancelledOrder_whenGettingSales_thenExcluded() throws Exception {
        placeOrder("Margherita", "40.00", 2, "keep"); // total 80.00, permanece
        String cancelId = placeOrder("Calabresa", "30.00", 1, "cancel"); // total 30.00
        mockMvc.perform(post("/api/v1/orders/{id}/cancel", cancelId)).andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/reports/sales").param("from", FROM).param("to", TO))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.grossRevenue").value(80.00))
            .andExpect(jsonPath("$.orderCount").value(1));
    }

    // ---------------------------------------------------------------------------------------------
    // US4 — produção da cozinha
    // ---------------------------------------------------------------------------------------------

    @Test
    @DisplayName("Kitchen production report counts a ticket through its lifecycle")
    void givenKitchenTicket_whenGettingProduction_thenCountsByStatus() throws Exception {
        String orderId = placeOrder("Margherita", "40.00", 2, "kitchen");
        mockMvc.perform(post("/api/v1/orders/{id}/advance", orderId)).andExpect(status().isOk()); // → PREPARING

        String ticketId = openTicket(orderId);

        // Recém-aberta: entra na fila (QUEUED).
        mockMvc.perform(get("/api/v1/reports/kitchen-production").param("from", FROM).param("to", TO))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.queued").value(1))
            .andExpect(jsonPath("$.ready").value(0));

        // Avança até pronta e confere a contagem de prontas e o tempo médio presente.
        mockMvc.perform(post("/api/v1/kitchen/tickets/{id}/start", ticketId)).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/kitchen/tickets/{id}/ready", ticketId)).andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/reports/kitchen-production").param("from", FROM).param("to", TO))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.ready").value(1))
            .andExpect(jsonPath("$.queued").value(0))
            .andExpect(jsonPath("$.averageProductionMinutes").isNumber());
    }

    private String openTicket(String orderId) throws Exception {
        String response = mockMvc.perform(post("/api/v1/kitchen/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\"}".formatted(orderId)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    // ---------------------------------------------------------------------------------------------
    // Validação do período (transversal aos quatro relatórios)
    // ---------------------------------------------------------------------------------------------

    @Test
    @DisplayName("Missing period yields 422 (business validation, not a 400 from the framework)")
    void givenNoPeriod_whenGettingSales_thenReturn422() throws Exception {
        mockMvc.perform(get("/api/v1/reports/sales"))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].code").value("reporting.validation_failed"));
    }

    @Test
    @DisplayName("Inverted period (to before from) yields 422")
    void givenInvertedPeriod_whenGettingSales_thenReturn422() throws Exception {
        mockMvc.perform(get("/api/v1/reports/sales")
                .param("from", "2026-12-31T23:59:59Z").param("to", "2026-12-01T00:00:00Z"))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].code").value("reporting.validation_failed"));
    }

    @Test
    @DisplayName("Empty period returns zeroed reports, not an error")
    void givenPeriodWithoutData_whenGettingSales_thenZeros() throws Exception {
        // Intervalo no passado, sem dados (os dados do teste nascem em 2026+).
        mockMvc.perform(get("/api/v1/reports/sales")
                .param("from", "2000-01-01T00:00:00Z").param("to", "2000-12-31T23:59:59Z"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.grossRevenue").value(0.00))
            .andExpect(jsonPath("$.orderCount").value(0))
            .andExpect(jsonPath("$.averageTicket").value(0.00));
    }
}
