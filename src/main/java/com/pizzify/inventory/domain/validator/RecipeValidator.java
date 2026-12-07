package com.pizzify.inventory.domain.validator;

import com.pizzify.inventory.domain.aggregate.Recipe;
import com.pizzify.inventory.domain.aggregate.RecipeItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.Validator;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Regras da ficha técnica: produto presente, itens não vazios, sem insumo repetido e {@code quantityPerUnit >
 * 0}. A existência do produto (ACL) e dos insumos (ativos) é garantida pelo {@code RecipeDefinitionService},
 * fora do agregado.
 */
public class RecipeValidator extends Validator {

    private final Recipe recipe;

    public RecipeValidator(final Recipe recipe, final ValidationHandler handler) {
        super(handler);
        this.recipe = recipe;
    }

    @Override
    public void validate() {
        validateProduct();
        validateItems();
    }

    private void validateProduct() {
        addErrorIf(
            recipe.getProductId() == null,
            InventoryErrorCodes.INVENTORY_RECIPE_ITEM_INVALID,
            "Produto da ficha técnica é obrigatório.",
            "productId"
        );
    }

    private void validateItems() {
        final List<RecipeItem> items = recipe.getItems();
        if (items == null || items.isEmpty()) {
            addError(
                InventoryErrorCodes.INVENTORY_RECIPE_ITEM_INVALID,
                "A ficha técnica deve ter ao menos um insumo.",
                "items");
            return;
        }

        final Set<StockItemId> seen = new HashSet<>();
        for (final RecipeItem item : items) {
            if (item.getQuantityPerUnit() == null || !item.getQuantityPerUnit().isPositive()) {
                addError(
                    InventoryErrorCodes.INVENTORY_RECIPE_ITEM_INVALID,
                    "A quantidade por unidade deve ser maior que zero.",
                    "items");
            }
            if (!seen.add(item.getStockItemId())) {
                addError(
                    InventoryErrorCodes.INVENTORY_RECIPE_ITEM_INVALID,
                    "A ficha técnica não pode repetir o mesmo insumo.",
                    "items");
            }
        }
    }
}
