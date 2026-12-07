package com.pizzify.inventory.application.recipe.retrieve.get;

import com.pizzify.inventory.application.common.RecipeResponse;
import com.pizzify.shared.application.Query;

import java.util.UUID;

public record GetRecipeByProductQuery(UUID productId) implements Query<RecipeResponse> {
}
