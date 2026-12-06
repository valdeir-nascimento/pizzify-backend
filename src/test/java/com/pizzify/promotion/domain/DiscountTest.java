package com.pizzify.promotion.domain;

import com.pizzify.promotion.domain.valueobject.Discount;
import com.pizzify.promotion.domain.valueobject.Money;
import com.pizzify.shared.domain.exception.DomainException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Discount value object")
class DiscountTest {

    @Test
    @DisplayName("percentage accepts 1..100")
    void givenInRange_whenPercentage_thenCreated() {
        assertThat(Discount.percentage(new BigDecimal("1")).value()).isEqualByComparingTo("1.00");
        assertThat(Discount.percentage(new BigDecimal("100")).value()).isEqualByComparingTo("100.00");
    }

    @Test
    @DisplayName("percentage rejects values outside 1..100")
    void givenOutOfRange_whenPercentage_thenThrow() {
        assertThatThrownBy(() -> Discount.percentage(new BigDecimal("0"))).isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> Discount.percentage(new BigDecimal("101"))).isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> Discount.percentage(null)).isInstanceOf(DomainException.class);
    }

    @Test
    @DisplayName("fixed requires a positive value")
    void givenNonPositive_whenFixed_thenThrow() {
        assertThatThrownBy(() -> Discount.fixed(new BigDecimal("0.00"))).isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> Discount.fixed(new BigDecimal("-5.00"))).isInstanceOf(DomainException.class);
    }

    @Test
    @DisplayName("computeOn percentage rounds to scale 2 and never exceeds the total")
    void givenPercentage_whenComputeOn_thenRoundedAndCapped() {
        Discount tenPercent = Discount.percentage(new BigDecimal("10"));

        assertThat(tenPercent.computeOn(Money.of(new BigDecimal("80.00"))).amount())
            .isEqualByComparingTo("8.00");
        // 33.33 * 10% = 3.333 -> 3.33
        assertThat(tenPercent.computeOn(Money.of(new BigDecimal("33.33"))).amount())
            .isEqualByComparingTo("3.33");
    }

    @Test
    @DisplayName("computeOn fixed is capped at the order total")
    void givenFixedGreaterThanTotal_whenComputeOn_thenCapped() {
        Discount fifty = Discount.fixed(new BigDecimal("50.00"));

        assertThat(fifty.computeOn(Money.of(new BigDecimal("30.00"))).amount())
            .isEqualByComparingTo("30.00");
        assertThat(fifty.computeOn(Money.of(new BigDecimal("80.00"))).amount())
            .isEqualByComparingTo("50.00");
    }
}
