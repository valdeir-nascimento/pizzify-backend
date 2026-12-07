package com.pizzify.inventory.application.facade;

import com.pizzify.inventory.application.common.RecipeResponse;
import com.pizzify.inventory.application.recipe.define.DefineRecipeCommand;
import com.pizzify.inventory.application.recipe.define.DefineRecipeUseCase;
import com.pizzify.inventory.application.recipe.retrieve.get.GetRecipeByProductQuery;
import com.pizzify.inventory.application.recipe.retrieve.get.GetRecipeByProductUseCase;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RecipeFacadeApplicationService implements RecipeFacade {

    private final DefineRecipeUseCase defineRecipeUseCase;
    private final GetRecipeByProductUseCase getRecipeByProductUseCase;

    @Override
    public Result<RecipeResponse> defineRecipe(final DefineRecipeCommand command) {
        return defineRecipeUseCase.execute(command);
    }

    @Override
    public Result<RecipeResponse> getRecipeByProduct(final GetRecipeByProductQuery query) {
        return getRecipeByProductUseCase.execute(query);
    }
}
