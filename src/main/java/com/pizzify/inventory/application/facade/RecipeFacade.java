package com.pizzify.inventory.application.facade;

import com.pizzify.inventory.application.common.RecipeResponse;
import com.pizzify.inventory.application.recipe.define.DefineRecipeCommand;
import com.pizzify.inventory.application.recipe.retrieve.get.GetRecipeByProductQuery;
import com.pizzify.shared.application.Result;

public interface RecipeFacade {

    Result<RecipeResponse> defineRecipe(DefineRecipeCommand command);

    Result<RecipeResponse> getRecipeByProduct(GetRecipeByProductQuery query);
}
