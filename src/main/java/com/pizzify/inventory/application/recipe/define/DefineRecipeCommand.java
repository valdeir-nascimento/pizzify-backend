package com.pizzify.inventory.application.recipe.define;

import com.pizzify.inventory.application.common.RecipeResponse;
import com.pizzify.inventory.domain.service.RecipeDefinitionService.RecipeItemDraft;
import com.pizzify.shared.application.Command;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record DefineRecipeCommand(UUID productId, List<Item> items) implements Command<RecipeResponse> {

    public record Item(UUID stockItemId, BigDecimal quantityPerUnit) {
    }

    public List<RecipeItemDraft> toDrafts() {
        return (items == null ? List.<Item>of() : items).stream()
            .map(it -> new RecipeItemDraft(it.stockItemId(), it.quantityPerUnit()))
            .toList();
    }
}
