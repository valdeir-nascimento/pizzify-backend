package com.pizzify.promotion.domain;

import com.pizzify.promotion.domain.valueobject.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Money value object (promotion)")
class MoneyTest {

    @Test
    @DisplayName("Rejects a null amount")
    void givenNull_whenCreating_thenThrow() {
        assertThatThrownBy(() -> Money.of(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Rejects a negative amount")
    void givenNegative_whenCreating_thenThrow() {
        assertThatThrownBy(() -> Money.of(new BigDecimal("-0.01"))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Rejects an amount with more than 2 decimal places")
    void givenMoreThanTwoDecimals_whenCreating_thenThrow() {
        assertThatThrownBy(() -> Money.of(new BigDecimal("39.999"))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Normalizes to scale 2")
    void givenOneDecimal_whenCreating_thenScaleIsTwo() {
        Money money = Money.of(new BigDecimal("39.9"));

        assertThat(money.amount()).isEqualByComparingTo("39.90");
        assertThat(money.amount().scale()).isEqualTo(2);
    }

    @Test
    @DisplayName("Computes a percentage rounding HALF_UP to scale 2")
    void givenMoney_whenPercentage_thenRoundHalfUp() {
        Money ten = Money.of(new BigDecimal("80.00")).percentage(new BigDecimal("10"));
        assertThat(ten.amount()).isEqualByComparingTo("8.00");

        // 33.33 * 10% = 3.333 -> 3.33 (HALF_UP)
        Money rounded = Money.of(new BigDecimal("33.33")).percentage(new BigDecimal("10"));
        assertThat(rounded.amount()).isEqualByComparingTo("3.33");
        assertThat(rounded.amount().scale()).isEqualTo(2);
    }

    @Test
    @DisplayName("min returns the smaller of two amounts")
    void givenTwoMoneys_whenMin_thenReturnSmaller() {
        Money a = Money.of(new BigDecimal("15.00"));
        Money b = Money.of(new BigDecimal("80.00"));

        assertThat(a.min(b)).isEqualTo(a);
        assertThat(b.min(a)).isEqualTo(a);
    }

    @Test
    @DisplayName("subtract floors at zero (never negative)")
    void givenSmallerThanOther_whenSubtract_thenFloorZero() {
        Money total = Money.of(new BigDecimal("30.00"));
        Money discount = Money.of(new BigDecimal("50.00"));

        Money result = total.subtract(discount);

        assertThat(result.amount()).isEqualByComparingTo("0.00");
    }

    @Test
    @DisplayName("subtract returns the difference when non-negative")
    void givenGreater_whenSubtract_thenDifference() {
        Money result = Money.of(new BigDecimal("80.00")).subtract(Money.of(new BigDecimal("8.00")));

        assertThat(result.amount()).isEqualByComparingTo("72.00");
    }

    @Test
    @DisplayName("isGreaterThanOrEqualTo compares amounts")
    void givenMoneys_whenComparing_thenReportOrder() {
        Money fifty = Money.of(new BigDecimal("50.00"));

        assertThat(Money.of(new BigDecimal("80.00")).isGreaterThanOrEqualTo(fifty)).isTrue();
        assertThat(fifty.isGreaterThanOrEqualTo(fifty)).isTrue();
        assertThat(Money.of(new BigDecimal("49.99")).isGreaterThanOrEqualTo(fifty)).isFalse();
    }
}
