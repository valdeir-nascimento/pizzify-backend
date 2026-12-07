package com.pizzify.inventory.application.recipe.retrieve.get;

import com.pizzify.inventory.application.common.InventoryRefusals;
import com.pizzify.inventory.application.common.RecipeResponse;
import com.pizzify.inventory.domain.gateway.RecipePersistenceGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetRecipeByProductUseCaseImpl implements GetRecipeByProductUseCase {

    private final RecipePersistenceGateway recipePersistence;

    @Override
    @Transactional(readOnly = true)
    public Result<RecipeResponse> execute(final GetRecipeByProductQuery query) {
        return recipePersistence.findByProductId(query.productId())
            .map(recipe -> Result.success(RecipeResponse.from(recipe)))
            .orElseGet(() -> Result.failure(InventoryRefusals.recipeNotFound()));
    }
}
