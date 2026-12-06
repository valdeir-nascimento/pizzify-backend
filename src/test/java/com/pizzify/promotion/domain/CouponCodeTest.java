package com.pizzify.promotion.domain;

import com.pizzify.promotion.domain.valueobject.CouponCode;
import com.pizzify.shared.domain.exception.DomainException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("CouponCode value object")
class CouponCodeTest {

    @Test
    @DisplayName("Normalizes to uppercase and trims surrounding whitespace")
    void givenRawCode_whenCreating_thenNormalized() {
        assertThat(CouponCode.of("pizza10 ").value()).isEqualTo("PIZZA10");
        assertThat(CouponCode.of("  Verao  ").value()).isEqualTo("VERAO");
    }

    @Test
    @DisplayName("Rejects a null/blank code")
    void givenBlank_whenCreating_thenThrow() {
        assertThatThrownBy(() -> CouponCode.of(null)).isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> CouponCode.of("   ")).isInstanceOf(DomainException.class);
    }

    @Test
    @DisplayName("Equals and hashCode by normalized value")
    void givenEquivalentRaw_whenComparing_thenEqual() {
        CouponCode a = CouponCode.of("pizza10 ");
        CouponCode b = CouponCode.of("PIZZA10");

        assertThat(a).isEqualTo(b);
        assertThat(a).hasSameHashCodeAs(b);
    }
}
