package com.pizzify.application.inventory.recipe.retrieve.get;

import com.pizzify.inventory.application.common.RecipeResponse;
import com.pizzify.inventory.application.recipe.retrieve.get.GetRecipeByProductQuery;
import com.pizzify.inventory.application.recipe.retrieve.get.GetRecipeByProductUseCaseImpl;
import com.pizzify.inventory.domain.aggregate.Recipe;
import com.pizzify.inventory.domain.aggregate.RecipeItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.inventory.domain.gateway.RecipePersistenceGateway;
import com.pizzify.inventory.domain.valueobject.Quantity;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetRecipeByProductUseCase")
class GetRecipeByProductUseCaseTest {

    @Mock
    RecipePersistenceGateway recipePersistence;

    @InjectMocks
    GetRecipeByProductUseCaseImpl useCase;

    private final UUID productId = UUID.randomUUID();

    @Test
    @DisplayName("Returns the recipe when it exists")
    void givenExistingRecipe_whenGetting_thenReturned() {
        final Recipe recipe = Recipe.define(productId,
            List.of(RecipeItem.of(StockItemId.newId(), Quantity.of(new BigDecimal("0.200")))));
        when(recipePersistence.findByProductId(productId)).thenReturn(Optional.of(recipe));

        final Result<RecipeResponse> result = useCase.execute(new GetRecipeByProductQuery(productId));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().productId()).isEqualTo(productId);
    }

    @Test
    @DisplayName("Fails with recipe.not_found (404) when absent")
    void givenMissingRecipe_whenGetting_thenNotFound() {
        when(recipePersistence.findByProductId(productId)).thenReturn(Optional.empty());

        final Result<RecipeResponse> result = useCase.execute(new GetRecipeByProductQuery(productId));

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(InventoryErrorCodes.INVENTORY_RECIPE_NOT_FOUND.code());
    }
}
