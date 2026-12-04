package com.pizzify.product.domain;

import com.pizzify.product.domain.aggregate.Category;
import com.pizzify.product.domain.enums.CatalogErrorCodes;
import com.pizzify.product.domain.enums.CategoryStatus;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Category aggregate")
class CategoryTest {

    @Test
    @DisplayName("Creates an active category from a valid name")
    void givenValidName_whenCreating_thenCategoryIsActive() {
        // when
        Category category = Category.create("  Pizzas  ");

        // then
        assertThat(category).isNotNull();
        assertThat(category.getStatus()).isEqualTo(CategoryStatus.ACTIVE);
        assertThat(category.getName()).isEqualTo("Pizzas");
        assertThat(category.isNew()).isTrue();
    }

    @Test
    @DisplayName("Does not create a category with a blank name")
    void givenBlankName_whenCreating_thenThrowNameRequiredError() {
        // when / then
        assertThatThrownBy(() -> Category.create("   "))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(CatalogErrorCodes.CATEGORY_NAME_REQUIRED));
    }

    @Test
    @DisplayName("Does not create a category with a name shorter than 2 characters")
    void givenTooShortName_whenCreating_thenThrowNameLengthError() {
        // when / then
        assertThatThrownBy(() -> Category.create("A"))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(CatalogErrorCodes.CATEGORY_NAME_LENGTH));
    }

    @Test
    @DisplayName("Does not create a category with a name longer than 60 characters")
    void givenTooLongName_whenCreating_thenThrowNameLengthError() {
        // given
        String longName = "P".repeat(61);

        // when / then
        assertThatThrownBy(() -> Category.create(longName))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(CatalogErrorCodes.CATEGORY_NAME_LENGTH));
    }

    @Test
    @DisplayName("Updates the name when valid, revalidating the new value")
    void givenValidName_whenUpdating_thenNameIsChanged() {
        // given
        Category category = Category.create("Pizzas");

        // when
        category.update("  Bebidas  ");

        // then
        assertThat(category.getName()).isEqualTo("Bebidas");
    }

    @Test
    @DisplayName("Rejects updating to an invalid name")
    void givenBlankName_whenUpdating_thenThrowNameRequiredError() {
        // given
        Category category = Category.create("Pizzas");

        // when / then
        assertThatThrownBy(() -> category.update("  "))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(CatalogErrorCodes.CATEGORY_NAME_REQUIRED));
    }

    @Test
    @DisplayName("Deactivates an active category")
    void givenActiveCategory_whenDeactivating_thenStatusBecomesInactive() {
        // given
        Category category = Category.create("Pizzas");

        // when
        category.deactivate();

        // then
        assertThat(category.getStatus()).isEqualTo(CategoryStatus.INACTIVE);
    }

    @Test
    @DisplayName("Rejects deactivating a category that is already inactive")
    void givenInactiveCategory_whenDeactivating_thenThrowAlreadyInactiveError() {
        // given
        Category category = Category.create("Pizzas");
        category.deactivate();

        // when / then
        assertThatThrownBy(category::deactivate)
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(CatalogErrorCodes.CATEGORY_ALREADY_INACTIVE));
        assertThat(category.getStatus()).isEqualTo(CategoryStatus.INACTIVE);
    }

    @Test
    @DisplayName("Rejects reactivating a category that is already active")
    void givenActiveCategory_whenReactivating_thenThrowAlreadyActiveError() {
        // given
        Category category = Category.create("Pizzas");

        // when / then
        assertThatThrownBy(category::reactivate)
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(CatalogErrorCodes.CATEGORY_ALREADY_ACTIVE));
    }

    @Test
    @DisplayName("Reactivates an inactive category")
    void givenInactiveCategory_whenReactivating_thenStatusBecomesActive() {
        // given
        Category category = Category.create("Pizzas");
        category.deactivate();

        // when
        category.reactivate();

        // then
        assertThat(category.getStatus()).isEqualTo(CategoryStatus.ACTIVE);
    }
}
