package com.pizzify.order.domain;

import com.pizzify.order.domain.valueobject.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Money value object")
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
    @DisplayName("Normalizes a single-decimal amount to scale 2")
    void givenOneDecimal_whenCreating_thenScaleIsTwo() {
        Money money = Money.of(new BigDecimal("39.9"));

        assertThat(money.amount()).isEqualByComparingTo("39.90");
        assertThat(money.amount().scale()).isEqualTo(2);
    }

    @Test
    @DisplayName("Multiplies by a quantity keeping scale 2")
    void givenMoney_whenMultiplying_thenScaleTwo() {
        Money subtotal = Money.of(new BigDecimal("39.90")).multiply(2);

        assertThat(subtotal.amount()).isEqualByComparingTo("79.80");
        assertThat(subtotal.amount().scale()).isEqualTo(2);
    }

    @Test
    @DisplayName("Adds two amounts keeping scale 2")
    void givenTwoMoneys_whenAdding_thenScaleTwo() {
        Money total = Money.of(new BigDecimal("39.90")).add(Money.of(new BigDecimal("8.00")));

        assertThat(total.amount()).isEqualByComparingTo("47.90");
        assertThat(total.amount().scale()).isEqualTo(2);
    }
}
