package com.pizzify.product.domain;

import com.pizzify.product.domain.enums.CatalogErrorCodes;
import com.pizzify.product.domain.valueobject.Price;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Price value object")
class PriceTest {

    @Test
    @DisplayName("Rejects a null amount as required")
    void givenNull_whenCreating_thenThrowRequired() {
        assertThatThrownBy(() -> Price.of(null))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(CatalogErrorCodes.PRODUCT_PRICE_REQUIRED));
    }

    @Test
    @DisplayName("Rejects zero as invalid")
    void givenZero_whenCreating_thenThrowInvalid() {
        assertThatThrownBy(() -> Price.of(BigDecimal.ZERO))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(CatalogErrorCodes.PRODUCT_PRICE_INVALID));
    }

    @Test
    @DisplayName("Rejects a negative amount as invalid")
    void givenNegative_whenCreating_thenThrowInvalid() {
        assertThatThrownBy(() -> Price.of(new BigDecimal("-1.00")))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(CatalogErrorCodes.PRODUCT_PRICE_INVALID));
    }

    @Test
    @DisplayName("Rejects more than two decimal places as invalid")
    void givenThreeDecimals_whenCreating_thenThrowInvalid() {
        assertThatThrownBy(() -> Price.of(new BigDecimal("39.999")))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(CatalogErrorCodes.PRODUCT_PRICE_INVALID));
    }

    @Test
    @DisplayName("Normalizes a valid amount to scale 2")
    void givenOneDecimal_whenCreating_thenNormalizeToScaleTwo() {
        Price price = Price.of(new BigDecimal("39.9"));

        assertThat(price.amount()).isEqualByComparingTo("39.90");
        assertThat(price.amount().scale()).isEqualTo(2);
    }
}
