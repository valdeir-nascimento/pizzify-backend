package com.pizzify.inventory.domain;

import com.pizzify.inventory.domain.valueobject.Quantity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Quantity value object")
class QuantityTest {

    @Test
    @DisplayName("of rejects null")
    void givenNull_whenCreating_thenThrow() {
        assertThatThrownBy(() -> Quantity.of(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("of rejects a scale greater than 3")
    void givenScaleTooHigh_whenCreating_thenThrow() {
        assertThatThrownBy(() -> Quantity.of(new BigDecimal("1.2345")))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("of rejects a negative value")
    void givenNegative_whenCreating_thenThrow() {
        assertThatThrownBy(() -> Quantity.of(new BigDecimal("-0.001")))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("ofTrusted admits a negative value (rupture)")
    void givenNegative_whenOfTrusted_thenAllowed() {
        Quantity quantity = Quantity.ofTrusted(new BigDecimal("-2.000"));

        assertThat(quantity.isNegative()).isTrue();
    }

    @Test
    @DisplayName("subtract has no floor: the result may be negative")
    void givenSmallBalance_whenSubtractingMore_thenNegative() {
        Quantity result = Quantity.of(new BigDecimal("1.000")).subtract(Quantity.of(new BigDecimal("3.000")));

        assertThat(result.isNegative()).isTrue();
        assertThat(result.amount()).isEqualByComparingTo("-2.000");
    }

    @Test
    @DisplayName("isLessThan compares magnitudes")
    void givenTwoQuantities_whenComparing_thenLessThanReflectsOrder() {
        assertThat(Quantity.of(new BigDecimal("2")).isLessThan(Quantity.of(new BigDecimal("5")))).isTrue();
        assertThat(Quantity.of(new BigDecimal("5")).isLessThan(Quantity.of(new BigDecimal("2")))).isFalse();
    }

    @Test
    @DisplayName("multiply scales by an integer factor")
    void givenQuantity_whenMultiplying_thenScaled() {
        Quantity result = Quantity.of(new BigDecimal("0.250")).multiply(4);

        assertThat(result.amount()).isEqualByComparingTo("1.000");
    }

    @Test
    @DisplayName("ZERO is the neutral starting balance")
    void givenZero_whenInspecting_thenIsZero() {
        assertThat(Quantity.ZERO.isZero()).isTrue();
    }

    @Test
    @DisplayName("equality is by value, ignoring trailing zeros")
    void givenSameValueDifferentScale_whenComparing_thenEqual() {
        assertThat(Quantity.of(new BigDecimal("2.0"))).isEqualTo(Quantity.of(new BigDecimal("2.000")));
    }
}
