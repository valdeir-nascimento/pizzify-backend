package com.pizzify.reporting.presentation;

import com.pizzify.reporting.application.common.CouponUsageReportResponse;
import com.pizzify.reporting.application.common.KitchenProductionReportResponse;
import com.pizzify.reporting.application.common.SalesReportResponse;
import com.pizzify.reporting.application.common.TopProductsResponse;
import com.pizzify.reporting.application.facade.ReportingFacade;
import com.pizzify.reporting.application.common.ReportingRefusals;
import com.pizzify.reporting.domain.enums.ReportingErrorCodes;
import com.pizzify.reporting.presentation.report.ReportController;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.handler.Notification;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReportController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("ReportController")
class ReportControllerTest {

    private static final String FROM = "2026-12-01T00:00:00Z";
    private static final String TO = "2026-12-31T23:59:59Z";

    @Autowired
    MockMvc mockMvc;

    @MockBean
    ReportingFacade reportingFacade;

    private Result<?> periodRequiredFailure() {
        final Notification notification = Notification.create();
        notification.append(ErrorMessage.of(
            ReportingErrorCodes.PERIOD_REQUIRED, "O período é obrigatório (from e to).", "from"));
        return Result.failure(ReportingRefusals.from(notification));
    }

    @Test
    @DisplayName("200 with the sales report for a valid period")
    void givenValidPeriod_whenGettingSales_thenReturn200() throws Exception {
        final SalesReportResponse response = new SalesReportResponse(
            Instant.parse(FROM), Instant.parse(TO),
            new BigDecimal("100.00"), new BigDecimal("8.00"), new BigDecimal("92.00"),
            2, new BigDecimal("46.00"));
        when(reportingFacade.sales(any())).thenReturn(Result.success(response));

        mockMvc.perform(get("/api/v1/reports/sales").param("from", FROM).param("to", TO))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.grossRevenue").value(100.00))
            .andExpect(jsonPath("$.netRevenue").value(92.00))
            .andExpect(jsonPath("$.orderCount").value(2))
            .andExpect(jsonPath("$.averageTicket").value(46.00));
    }

    @Test
    @DisplayName("422 when the period is missing")
    @SuppressWarnings("unchecked")
    void givenMissingPeriod_whenGettingSales_thenReturn422() throws Exception {
        when(reportingFacade.sales(any())).thenReturn((Result<SalesReportResponse>) periodRequiredFailure());

        mockMvc.perform(get("/api/v1/reports/sales"))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].code").value(ReportingErrorCodes.VALIDATION_FAILED.code()));
    }

    @Test
    @DisplayName("200 with the top products, echoing criterion and limit")
    void givenValidPeriod_whenGettingTopProducts_thenReturn200() throws Exception {
        final TopProductsResponse response = new TopProductsResponse(
            Instant.parse(FROM), Instant.parse(TO), "revenue", 1,
            List.of(new TopProductsResponse.ProductSalesResponse(
                UUID.randomUUID(), "Margherita", 3, new BigDecimal("120.00"))));
        when(reportingFacade.topProducts(any())).thenReturn(Result.success(response));

        mockMvc.perform(get("/api/v1/reports/top-products")
                .param("from", FROM).param("to", TO).param("sortBy", "revenue").param("limit", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sortBy").value("revenue"))
            .andExpect(jsonPath("$.limit").value(1))
            .andExpect(jsonPath("$.items[0].productName").value("Margherita"))
            .andExpect(jsonPath("$.items[0].totalQuantity").value(3))
            .andExpect(jsonPath("$.items[0].totalRevenue").value(120.00));
    }

    @Test
    @DisplayName("200 with the coupon usage report")
    void givenValidPeriod_whenGettingCouponUsage_thenReturn200() throws Exception {
        final CouponUsageReportResponse response = new CouponUsageReportResponse(
            Instant.parse(FROM), Instant.parse(TO), 3, new BigDecimal("34.00"),
            List.of(new CouponUsageReportResponse.CouponUsageLineResponse("PIZZA10", 2, new BigDecimal("14.00"))));
        when(reportingFacade.couponUsage(any())).thenReturn(Result.success(response));

        mockMvc.perform(get("/api/v1/reports/coupon-usage").param("from", FROM).param("to", TO))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.ordersWithCoupon").value(3))
            .andExpect(jsonPath("$.totalDiscount").value(34.00))
            .andExpect(jsonPath("$.byCoupon[0].couponCode").value("PIZZA10"))
            .andExpect(jsonPath("$.byCoupon[0].uses").value(2));
    }

    @Test
    @DisplayName("200 with the kitchen production report")
    void givenValidPeriod_whenGettingKitchenProduction_thenReturn200() throws Exception {
        final KitchenProductionReportResponse response = new KitchenProductionReportResponse(
            Instant.parse(FROM), Instant.parse(TO), 1, 2, 3, 0, new BigDecimal("15.00"));
        when(reportingFacade.kitchenProduction(any())).thenReturn(Result.success(response));

        mockMvc.perform(get("/api/v1/reports/kitchen-production").param("from", FROM).param("to", TO))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.queued").value(1))
            .andExpect(jsonPath("$.inProgress").value(2))
            .andExpect(jsonPath("$.ready").value(3))
            .andExpect(jsonPath("$.averageProductionMinutes").value(15.00));
    }
}
