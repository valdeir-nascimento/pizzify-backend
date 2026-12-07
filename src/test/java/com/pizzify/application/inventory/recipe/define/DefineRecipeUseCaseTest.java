package com.pizzify.application.inventory.recipe.define;

import com.pizzify.inventory.application.common.RecipeResponse;
import com.pizzify.inventory.application.recipe.define.DefineRecipeCommand;
import com.pizzify.inventory.application.recipe.define.DefineRecipeUseCaseImpl;
import com.pizzify.inventory.domain.aggregate.Recipe;
import com.pizzify.inventory.domain.aggregate.RecipeItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.inventory.domain.gateway.RecipePersistenceGateway;
import com.pizzify.inventory.domain.service.RecipeDefinitionService;
import com.pizzify.inventory.domain.valueobject.Quantity;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("DefineRecipeUseCase")
class DefineRecipeUseCaseTest {

    @Mock
    RecipeDefinitionService recipeDefinition;

    @Mock
    RecipePersistenceGateway recipePersistence;

    @InjectMocks
    DefineRecipeUseCaseImpl useCase;

    private final UUID productId = UUID.randomUUID();
    private final StockItemId flourId = StockItemId.newId();

    private DefineRecipeCommand command() {
        return new DefineRecipeCommand(productId,
            List.of(new DefineRecipeCommand.Item(flourId.getValue(), new BigDecimal("0.200"))));
    }

    @Test
    @DisplayName("Defines the recipe and persists it (upsert)")
    void givenValidCommand_whenDefining_thenSaved() {
        final Recipe recipe = Recipe.define(productId,
            List.of(RecipeItem.of(flourId, Quantity.of(new BigDecimal("0.200")))));
        when(recipePersistence.findByProductId(productId)).thenReturn(Optional.empty());
        when(recipeDefinition.define(eq(productId), any(), isNull())).thenReturn(recipe);
        when(recipePersistence.save(recipe)).thenReturn(recipe);

        final Result<RecipeResponse> result = useCase.execute(command());

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().productId()).isEqualTo(productId);
        assertThat(result.value().items()).hasSize(1);
    }

    @Test
    @DisplayName("Fails (422) when the product does not exist")
    void givenMissingProduct_whenDefining_thenValidationFailed() {
        when(recipePersistence.findByProductId(productId)).thenReturn(Optional.empty());
        when(recipeDefinition.define(eq(productId), any(), isNull())).thenThrow(
            DomainException.with(ErrorMessage.of(
                InventoryErrorCodes.INVENTORY_RECIPE_PRODUCT_NOT_FOUND, "Produto não existe.", "productId")));

        final Result<RecipeResponse> result = useCase.execute(command());

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("productId");
    }

    @Test
    @DisplayName("Fails (422) when an item is invalid")
    void givenInvalidItem_whenDefining_thenValidationFailed() {
        when(recipePersistence.findByProductId(productId)).thenReturn(Optional.empty());
        when(recipeDefinition.define(eq(productId), any(), isNull())).thenThrow(
            DomainException.with(ErrorMessage.of(
                InventoryErrorCodes.INVENTORY_RECIPE_ITEM_INVALID, "Insumo inválido.", "items")));

        final Result<RecipeResponse> result = useCase.execute(command());

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("items");
    }
}
