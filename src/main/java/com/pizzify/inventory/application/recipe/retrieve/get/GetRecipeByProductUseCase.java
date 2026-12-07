package com.pizzify.inventory.application.recipe.retrieve.get;

import com.pizzify.inventory.application.common.RecipeResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetRecipeByProductUseCase extends QueryUseCase<GetRecipeByProductQuery, RecipeResponse> {
}
