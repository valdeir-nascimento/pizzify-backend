package com.pizzify.reporting.domain;

import com.pizzify.reporting.domain.report.CouponUsageLine;
import com.pizzify.reporting.domain.report.CouponUsageReport;
import com.pizzify.reporting.domain.service.CouponUsageCalculator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.pizzify.reporting.support.ReportingTestData.couponUsage;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("CouponUsageCalculator")
class CouponUsageCalculatorTest {

    private final CouponUsageCalculator calculator = new CouponUsageCalculator();

    @Test
    @DisplayName("Counts applications and sums the total discount granted")
    void givenApplications_whenCalculating_thenCountAndTotal() {
        final CouponUsageReport report = calculator.calculate(List.of(
            couponUsage("PIZZA10", "8.00"),
            couponUsage("PIZZA10", "6.00"),
            couponUsage("VERAO20", "20.00")));

        assertThat(report.ordersWithCoupon()).isEqualTo(3);
        assertThat(report.totalDiscount().amount()).isEqualByComparingTo("34.00");
    }

    @Test
    @DisplayName("Groups per coupon code with uses and discount, sorted by uses descending")
    void givenApplications_whenCalculating_thenGroupedAndSortedByUses() {
        final CouponUsageReport report = calculator.calculate(List.of(
            couponUsage("PIZZA10", "8.00"),
            couponUsage("PIZZA10", "6.00"),
            couponUsage("VERAO20", "20.00")));

        assertThat(report.byCoupon()).hasSize(2);
        final CouponUsageLine first = report.byCoupon().getFirst();
        assertThat(first.couponCode()).isEqualTo("PIZZA10");
        assertThat(first.uses()).isEqualTo(2);
        assertThat(first.totalDiscount().amount()).isEqualByComparingTo("14.00");

        final CouponUsageLine second = report.byCoupon().get(1);
        assertThat(second.couponCode()).isEqualTo("VERAO20");
        assertThat(second.uses()).isEqualTo(1);
        assertThat(second.totalDiscount().amount()).isEqualByComparingTo("20.00");
    }

    @Test
    @DisplayName("Breaks ties on uses by coupon code ascending")
    void givenEqualUses_whenCalculating_thenTieBrokenByCode() {
        final CouponUsageReport report = calculator.calculate(List.of(
            couponUsage("ZETA", "5.00"),
            couponUsage("ALPHA", "5.00")));

        assertThat(report.byCoupon()).extracting(CouponUsageLine::couponCode)
            .containsExactly("ALPHA", "ZETA");
    }

    @Test
    @DisplayName("Empty period yields zero usage and an empty breakdown")
    void givenNoApplications_whenCalculating_thenZeros() {
        final CouponUsageReport report = calculator.calculate(List.of());

        assertThat(report.ordersWithCoupon()).isZero();
        assertThat(report.totalDiscount().amount()).isEqualByComparingTo("0.00");
        assertThat(report.byCoupon()).isEmpty();
    }
}
