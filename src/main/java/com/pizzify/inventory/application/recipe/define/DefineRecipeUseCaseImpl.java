package com.pizzify.inventory.application.recipe.define;

import com.pizzify.inventory.application.common.InventoryRefusals;
import com.pizzify.inventory.application.common.RecipeResponse;
import com.pizzify.inventory.domain.aggregate.Recipe;
import com.pizzify.inventory.domain.gateway.RecipePersistenceGateway;
import com.pizzify.inventory.domain.service.RecipeDefinitionService;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DefineRecipeUseCaseImpl implements DefineRecipeUseCase {

    private final RecipeDefinitionService recipeDefinition;
    private final RecipePersistenceGateway recipePersistence;

    @Override
    @Transactional
    public Result<RecipeResponse> execute(final DefineRecipeCommand command) {
        final Notification notification = Notification.create();

        final Recipe recipe = notification.validate(() -> {
            final Recipe existing = recipePersistence.findByProductId(command.productId()).orElse(null);
            return recipeDefinition.define(command.productId(), command.toDrafts(), existing);
        });

        if (notification.hasErrors()) {
            return Result.failure(InventoryRefusals.from(notification));
        }

        final Recipe saved = recipePersistence.save(recipe);
        return Result.success(RecipeResponse.from(saved));
    }
}
