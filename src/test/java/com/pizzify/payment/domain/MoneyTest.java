package com.pizzify.payment.domain;

import com.pizzify.payment.domain.valueobject.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Money value object")
class MoneyTest {

    @Test
    @DisplayName("Normalizes to scale 2")
    void givenRawAmount_whenCreating_thenScaleTwo() {
        assertThat(Money.of(new BigDecimal("10.5")).amount()).isEqualTo(new BigDecimal("10.50"));
        assertThat(Money.of(new BigDecimal("10")).amount()).isEqualTo(new BigDecimal("10.00"));
    }

    @Test
    @DisplayName("Rejects null or more than 2 decimal places")
    void givenInvalidRaw_whenCreating_thenThrow() {
        assertThatThrownBy(() -> Money.of(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Money.of(new BigDecimal("10.555"))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("ofTrusted reconstitutes rounding HALF_UP")
    void givenValue_whenOfTrusted_thenRounded() {
        assertThat(Money.ofTrusted(new BigDecimal("10.555")).amount()).isEqualTo(new BigDecimal("10.56"));
    }

    @Test
    @DisplayName("subtract does not floor: can produce a negative result")
    void givenDiscountGreaterThanTotal_whenSubtracting_thenNegative() {
        Money result = Money.of(new BigDecimal("10.00")).subtract(Money.of(new BigDecimal("15.00")));

        assertThat(result.amount()).isEqualTo(new BigDecimal("-5.00"));
        assertThat(result.isNegative()).isTrue();
    }

    @Test
    @DisplayName("subtract composes the net amount (total - discount)")
    void givenTotalAndDiscount_whenSubtracting_thenNet() {
        Money net = Money.of(new BigDecimal("79.80")).subtract(Money.of(new BigDecimal("8.00")));

        assertThat(net.amount()).isEqualTo(new BigDecimal("71.80"));
        assertThat(net.isNegative()).isFalse();
    }

    @Test
    @DisplayName("ZERO is zero and not negative")
    void zeroIsZero() {
        assertThat(Money.ZERO.amount()).isEqualTo(new BigDecimal("0.00"));
        assertThat(Money.ZERO.isNegative()).isFalse();
    }

    @Test
    @DisplayName("Equality and hashCode are by value")
    void equalityByValue() {
        Money a = Money.of(new BigDecimal("12.30"));
        Money b = Money.of(new BigDecimal("12.3"));

        assertThat(a).isEqualTo(b).hasSameHashCodeAs(b);
    }
}
