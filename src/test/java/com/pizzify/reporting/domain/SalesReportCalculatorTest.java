package com.pizzify.reporting.domain;

import com.pizzify.reporting.domain.gateway.view.CouponUsage;
import com.pizzify.reporting.domain.gateway.view.OrderSales;
import com.pizzify.reporting.domain.report.SalesReport;
import com.pizzify.reporting.domain.service.SalesReportCalculator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static com.pizzify.reporting.support.ReportingTestData.anOrderSales;
import static com.pizzify.reporting.support.ReportingTestData.couponUsage;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SalesReportCalculator")
class SalesReportCalculatorTest {

    private final SalesReportCalculator calculator = new SalesReportCalculator();

    @Test
    @DisplayName("Sums gross revenue over non-cancelled orders")
    void givenOrders_whenCalculating_thenGrossIsSumOfNonCancelled() {
        final SalesReport report = calculator.calculate(
            List.of(
                anOrderSales().withTotal("80.00").build(),
                anOrderSales().withTotal("20.00").build()),
            List.of());

        assertThat(report.grossRevenue().amount()).isEqualByComparingTo("100.00");
        assertThat(report.orderCount()).isEqualTo(2);
    }

    @Test
    @DisplayName("Excludes cancelled orders from revenue and count")
    void givenCancelledOrder_whenCalculating_thenExcluded() {
        final SalesReport report = calculator.calculate(
            List.of(
                anOrderSales().withTotal("80.00").build(),
                anOrderSales().withTotal("50.00").cancelled().build()),
            List.of());

        assertThat(report.grossRevenue().amount()).isEqualByComparingTo("80.00");
        assertThat(report.orderCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("Net revenue is gross minus discounts matched to considered orders by orderId")
    void givenDiscounts_whenCalculating_thenNetIsGrossMinusMatchedDiscounts() {
        final UUID withCoupon = UUID.randomUUID();
        final UUID withoutCoupon = UUID.randomUUID();

        final SalesReport report = calculator.calculate(
            List.of(
                anOrderSales().withOrderId(withCoupon).withTotal("80.00").build(),
                anOrderSales().withOrderId(withoutCoupon).withTotal("20.00").build()),
            List.of(couponUsage(withCoupon, "PIZZA10", "8.00")));

        assertThat(report.grossRevenue().amount()).isEqualByComparingTo("100.00");
        assertThat(report.totalDiscount().amount()).isEqualByComparingTo("8.00");
        assertThat(report.netRevenue().amount()).isEqualByComparingTo("92.00");
    }

    @Test
    @DisplayName("Ignores discounts whose order is cancelled or absent among considered orders")
    void givenDiscountForCancelledOrder_whenCalculating_thenDiscountNotDeducted() {
        final UUID cancelled = UUID.randomUUID();

        final SalesReport report = calculator.calculate(
            List.of(
                anOrderSales().withTotal("80.00").build(),
                anOrderSales().withOrderId(cancelled).withTotal("50.00").cancelled().build()),
            List.of(couponUsage(cancelled, "PIZZA10", "5.00")));

        assertThat(report.grossRevenue().amount()).isEqualByComparingTo("80.00");
        assertThat(report.totalDiscount().amount()).isEqualByComparingTo("0.00");
        assertThat(report.netRevenue().amount()).isEqualByComparingTo("80.00");
    }

    @Test
    @DisplayName("Average ticket is net revenue divided by the order count")
    void givenOrders_whenCalculating_thenAverageTicketIsNetOverCount() {
        final SalesReport report = calculator.calculate(
            List.of(
                anOrderSales().withTotal("80.00").build(),
                anOrderSales().withTotal("40.00").build()),
            List.of());

        assertThat(report.netRevenue().amount()).isEqualByComparingTo("120.00");
        assertThat(report.averageTicket().amount()).isEqualByComparingTo("60.00");
    }

    @Test
    @DisplayName("Empty period yields zeros and a zero average ticket (no division by zero)")
    void givenNoOrders_whenCalculating_thenZeros() {
        final SalesReport report = calculator.calculate(List.of(), List.of());

        assertThat(report.grossRevenue().amount()).isEqualByComparingTo("0.00");
        assertThat(report.netRevenue().amount()).isEqualByComparingTo("0.00");
        assertThat(report.orderCount()).isZero();
        assertThat(report.averageTicket().amount()).isEqualByComparingTo("0.00");
    }

    @Test
    @DisplayName("All orders cancelled yields zeros and a zero average ticket")
    void givenAllCancelled_whenCalculating_thenZeros() {
        final SalesReport report = calculator.calculate(
            List.of(anOrderSales().withTotal("80.00").cancelled().build()),
            List.of(couponUsage("PIZZA10", "8.00")));

        assertThat(report.grossRevenue().amount()).isEqualByComparingTo("0.00");
        assertThat(report.orderCount()).isZero();
        assertThat(report.averageTicket().amount()).isEqualByComparingTo("0.00");
    }
}
