package com.pizzify.reporting.domain;

import com.pizzify.reporting.domain.valueobject.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Money (reporting)")
class MoneyTest {

    @Test
    @DisplayName("Normalizes to scale 2 (HALF_UP)")
    void givenRawAmount_whenOf_thenNormalizedToScaleTwo() {
        assertThat(Money.of(new BigDecimal("10.005")).amount()).isEqualByComparingTo("10.01");
        assertThat(Money.of(new BigDecimal("10")).amount()).isEqualByComparingTo("10.00");
    }

    @Test
    @DisplayName("Rejects null and negative amounts")
    void givenInvalidAmount_whenOf_thenThrows() {
        assertThatThrownBy(() -> Money.of(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Money.of(new BigDecimal("-0.01"))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Adds keeping scale 2")
    void givenTwoValues_whenAdd_thenSums() {
        assertThat(Money.of(new BigDecimal("10.10")).add(Money.of(new BigDecimal("5.05"))).amount())
            .isEqualByComparingTo("15.15");
    }

    @Test
    @DisplayName("Subtracts with a floor at zero (never negative)")
    void givenSubtrahendGreaterThanMinuend_whenSubtract_thenZero() {
        assertThat(Money.of(new BigDecimal("5.00")).subtract(Money.of(new BigDecimal("8.00"))).amount())
            .isEqualByComparingTo("0.00");
        assertThat(Money.of(new BigDecimal("8.00")).subtract(Money.of(new BigDecimal("3.00"))).amount())
            .isEqualByComparingTo("5.00");
    }

    @Test
    @DisplayName("Divides by a positive integer (HALF_UP)")
    void givenDivisor_whenDivide_thenRounds() {
        assertThat(Money.of(new BigDecimal("100.00")).divide(3).amount()).isEqualByComparingTo("33.33");
    }

    @Test
    @DisplayName("Dividing by zero yields zero (no arithmetic error)")
    void givenZeroDivisor_whenDivide_thenZero() {
        assertThat(Money.of(new BigDecimal("100.00")).divide(0).amount()).isEqualByComparingTo("0.00");
    }

    @Test
    @DisplayName("Equality compares by numeric value, ignoring trailing zeros")
    void givenSameValueDifferentScale_whenEquals_thenEqual() {
        assertThat(Money.of(new BigDecimal("10.00"))).isEqualTo(Money.of(new BigDecimal("10.000")));
        assertThat(Money.of(new BigDecimal("10.00"))).hasSameHashCodeAs(Money.of(new BigDecimal("10.0")));
    }
}
