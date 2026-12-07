package com.pizzify.inventory.domain;

import com.pizzify.inventory.domain.aggregate.Recipe;
import com.pizzify.inventory.domain.aggregate.RecipeItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.inventory.domain.valueobject.Quantity;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Recipe aggregate")
class RecipeTest {

    private static final UUID PRODUCT = UUID.randomUUID();
    private static final StockItemId FLOUR = StockItemId.newId();
    private static final StockItemId CHEESE = StockItemId.newId();

    private static RecipeItem item(final StockItemId id, final String qty) {
        return RecipeItem.of(id, Quantity.of(new BigDecimal(qty)));
    }

    @Test
    @DisplayName("define builds a recipe with distinct items and positive quantities")
    void givenDistinctPositiveItems_whenDefining_thenCreated() {
        final Recipe recipe = Recipe.define(PRODUCT, List.of(item(FLOUR, "0.200"), item(CHEESE, "0.150")));

        assertThat(recipe.getProductId()).isEqualTo(PRODUCT);
        assertThat(recipe.getItems()).hasSize(2);
        assertThat(recipe.getId()).isNotNull();
    }

    @Test
    @DisplayName("define rejects an empty item list")
    void givenNoItems_whenDefining_thenThrowItemInvalid() {
        assertThatThrownBy(() -> Recipe.define(PRODUCT, List.of()))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(InventoryErrorCodes.INVENTORY_RECIPE_ITEM_INVALID));
    }

    @Test
    @DisplayName("define rejects a repeated stock item")
    void givenRepeatedItem_whenDefining_thenThrowItemInvalid() {
        assertThatThrownBy(() -> Recipe.define(PRODUCT, List.of(item(FLOUR, "0.200"), item(FLOUR, "0.100"))))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(InventoryErrorCodes.INVENTORY_RECIPE_ITEM_INVALID));
    }

    @Test
    @DisplayName("redefine replaces the items keeping the same id")
    void givenRecipe_whenRedefining_thenItemsReplaced() {
        final Recipe recipe = Recipe.define(PRODUCT, List.of(item(FLOUR, "0.200")));
        final var originalId = recipe.getId();

        recipe.redefine(List.of(item(FLOUR, "0.300"), item(CHEESE, "0.150")));

        assertThat(recipe.getId()).isEqualTo(originalId);
        assertThat(recipe.getItems()).hasSize(2);
        assertThat(recipe.getItems().getFirst().getQuantityPerUnit()).isEqualTo(Quantity.of(new BigDecimal("0.300")));
    }
}
