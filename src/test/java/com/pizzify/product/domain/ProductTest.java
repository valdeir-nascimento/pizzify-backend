package com.pizzify.product.domain;

import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.domain.aggregate.Product;
import com.pizzify.product.domain.enums.CatalogErrorCodes;
import com.pizzify.product.domain.enums.ProductAvailability;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Product aggregate")
class ProductTest {

    private static final BigDecimal VALID_PRICE = new BigDecimal("39.90");

    private Product validProduct() {
        return Product.create("Marguerita", "Clássica", CategoryId.newId(), VALID_PRICE);
    }

    @Test
    @DisplayName("Creates an available product from valid data")
    void givenValidData_whenCreating_thenProductIsAvailable() {
        Product product = validProduct();

        assertThat(product.getAvailability()).isEqualTo(ProductAvailability.AVAILABLE);
        assertThat(product.getName()).isEqualTo("Marguerita");
        assertThat(product.isNew()).isTrue();
    }

    @Test
    @DisplayName("Trims a blank description to null")
    void givenBlankDescription_whenCreating_thenDescriptionIsNull() {
        Product product = Product.create("Marguerita", "   ", CategoryId.newId(), VALID_PRICE);

        assertThat(product.getDescription()).isNull();
    }

    @Test
    @DisplayName("Rejects a name shorter than 2 characters")
    void givenTooShortName_whenCreating_thenThrowNameLength() {
        assertThatThrownBy(() -> Product.create("A", null, CategoryId.newId(), VALID_PRICE))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(CatalogErrorCodes.PRODUCT_NAME_LENGTH));
    }

    @Test
    @DisplayName("Rejects a description longer than 500 characters")
    void givenTooLongDescription_whenCreating_thenThrowDescriptionLength() {
        String longDescription = "x".repeat(501);

        assertThatThrownBy(() -> Product.create("Marguerita", longDescription, CategoryId.newId(), VALID_PRICE))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(CatalogErrorCodes.PRODUCT_DESCRIPTION_LENGTH));
    }

    @Test
    @DisplayName("Rejects a missing category")
    void givenNullCategory_whenCreating_thenThrowCategoryRequired() {
        assertThatThrownBy(() -> Product.create("Marguerita", null, null, VALID_PRICE))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(CatalogErrorCodes.PRODUCT_CATEGORY_REQUIRED));
    }

    @Test
    @DisplayName("Accumulates every validation error in a single refusal")
    void givenMultipleInvalidFields_whenCreating_thenAccumulateAllErrors() {
        assertThatThrownBy(() -> Product.create("", null, null, null))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(
                    CatalogErrorCodes.PRODUCT_NAME_REQUIRED,
                    CatalogErrorCodes.PRODUCT_CATEGORY_REQUIRED,
                    CatalogErrorCodes.PRODUCT_PRICE_REQUIRED));
    }

    @Test
    @DisplayName("Rejects deactivating a product that is already unavailable")
    void givenUnavailableProduct_whenDeactivating_thenThrowAlreadyUnavailable() {
        Product product = validProduct();
        product.deactivate();

        assertThatThrownBy(product::deactivate)
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(CatalogErrorCodes.PRODUCT_ALREADY_UNAVAILABLE));
    }

    @Test
    @DisplayName("Rejects reactivating a product that is already available")
    void givenAvailableProduct_whenReactivating_thenThrowAlreadyAvailable() {
        Product product = validProduct();

        assertThatThrownBy(product::reactivate)
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(CatalogErrorCodes.PRODUCT_ALREADY_AVAILABLE));
    }
}
