package com.pizzify.inventory.domain;

import com.pizzify.inventory.domain.aggregate.Recipe;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.inventory.domain.gateway.ProductExistenceGateway;
import com.pizzify.inventory.domain.gateway.StockItemPersistenceGateway;
import com.pizzify.inventory.domain.service.RecipeDefinitionService;
import com.pizzify.inventory.domain.service.RecipeDefinitionService.RecipeItemDraft;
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

import static com.pizzify.inventory.support.StockItemTestDataBuilder.aStockItem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RecipeDefinitionService")
class RecipeDefinitionServiceTest {

    @Mock
    ProductExistenceGateway productExistence;

    @Mock
    StockItemPersistenceGateway stockItemPersistence;

    @InjectMocks
    RecipeDefinitionService service;

    private final UUID productId = UUID.randomUUID();
    private final StockItemId flourId = StockItemId.newId();

    @Test
    @DisplayName("Builds the recipe when product and items exist and are active")
    void givenValidProductAndItems_whenDefining_thenRecipeBuilt() {
        when(productExistence.exists(productId)).thenReturn(true);
        when(stockItemPersistence.findById(flourId))
            .thenReturn(Optional.of(aStockItem().withId(flourId).active().build()));

        final Recipe recipe = service.define(
            productId, List.of(new RecipeItemDraft(flourId.getValue(), new BigDecimal("0.200"))), null);

        assertThat(recipe.getProductId()).isEqualTo(productId);
        assertThat(recipe.getItems()).hasSize(1);
    }

    @Test
    @DisplayName("Fails with recipe.product.not_found when the product does not exist")
    void givenMissingProduct_whenDefining_thenThrowProductNotFound() {
        when(productExistence.exists(productId)).thenReturn(false);

        assertThatThrownBy(() -> service.define(
            productId, List.of(new RecipeItemDraft(flourId.getValue(), new BigDecimal("0.200"))), null))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(InventoryErrorCodes.INVENTORY_RECIPE_PRODUCT_NOT_FOUND));
    }

    @Test
    @DisplayName("Fails with recipe.item.invalid when a stock item is inactive")
    void givenInactiveItem_whenDefining_thenThrowItemInvalid() {
        when(productExistence.exists(productId)).thenReturn(true);
        when(stockItemPersistence.findById(flourId))
            .thenReturn(Optional.of(aStockItem().withId(flourId).inactive().build()));

        assertThatThrownBy(() -> service.define(
            productId, List.of(new RecipeItemDraft(flourId.getValue(), new BigDecimal("0.200"))), null))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(InventoryErrorCodes.INVENTORY_RECIPE_ITEM_INVALID));
    }

    @Test
    @DisplayName("Fails with recipe.item.invalid when quantityPerUnit is not positive")
    void givenNonPositiveQuantity_whenDefining_thenThrowItemInvalid() {
        when(productExistence.exists(productId)).thenReturn(true);
        lenient().when(stockItemPersistence.findById(flourId))
            .thenReturn(Optional.of(aStockItem().withId(flourId).active().build()));

        assertThatThrownBy(() -> service.define(
            productId, List.of(new RecipeItemDraft(flourId.getValue(), BigDecimal.ZERO)), null))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(InventoryErrorCodes.INVENTORY_RECIPE_ITEM_INVALID));
    }
}
