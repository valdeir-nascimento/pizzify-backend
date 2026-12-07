package com.pizzify.inventory.presentation.recipe.request;

import com.pizzify.inventory.application.recipe.define.DefineRecipeCommand;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record DefineRecipeRequest(List<Item> items) {

    public record Item(UUID stockItemId, BigDecimal quantityPerUnit) {
    }

    public DefineRecipeCommand from(final UUID productId) {
        final List<DefineRecipeCommand.Item> commandItems = (items == null ? List.<Item>of() : items).stream()
            .map(it -> new DefineRecipeCommand.Item(it.stockItemId(), it.quantityPerUnit()))
            .toList();
        return new DefineRecipeCommand(productId, commandItems);
    }
}
