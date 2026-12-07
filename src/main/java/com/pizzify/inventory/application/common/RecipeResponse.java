package com.pizzify.inventory.application.common;

import com.pizzify.inventory.domain.aggregate.Recipe;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record RecipeResponse(UUID id, UUID productId, List<Item> items) {

    public record Item(UUID stockItemId, BigDecimal quantityPerUnit) {
    }

    public static RecipeResponse from(final Recipe recipe) {
        final List<Item> items = recipe.getItems().stream()
            .map(it -> new Item(it.getStockItemId().getValue(), it.getQuantityPerUnit().amount()))
            .toList();
        return new RecipeResponse(recipe.getId().getValue(), recipe.getProductId(), items);
    }
}
