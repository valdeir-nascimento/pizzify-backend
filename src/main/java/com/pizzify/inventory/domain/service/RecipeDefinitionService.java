package com.pizzify.inventory.domain.service;

import com.pizzify.inventory.domain.aggregate.Recipe;
import com.pizzify.inventory.domain.aggregate.RecipeItem;
import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.inventory.domain.enums.StockItemStatus;
import com.pizzify.inventory.domain.gateway.ProductExistenceGateway;
import com.pizzify.inventory.domain.gateway.StockItemPersistenceGateway;
import com.pizzify.inventory.domain.valueobject.Quantity;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Monta/atualiza a ficha técnica garantindo as invariantes que dependem de outros recursos: o produto existe
 * (via {@link ProductExistenceGateway}, ACL do catálogo 004) e cada insumo existe e está ativo (via
 * {@link StockItemPersistenceGateway}). As regras estruturais (itens não vazios, sem repetição,
 * {@code quantityPerUnit > 0}) ficam no {@code RecipeValidator}, acionado por {@code Recipe.define/redefine}.
 */
public class RecipeDefinitionService {

    private static final int MAX_SCALE = 3;

    private final ProductExistenceGateway productExistence;
    private final StockItemPersistenceGateway stockItemPersistence;

    public RecipeDefinitionService(
        final ProductExistenceGateway productExistence,
        final StockItemPersistenceGateway stockItemPersistence) {
        this.productExistence = productExistence;
        this.stockItemPersistence = stockItemPersistence;
    }

    /**
     * Define (ou redefine, quando {@code existing} é informado) a ficha do produto.
     *
     * @throws DomainException {@code inventory.recipe.product.not_found} quando o produto não existe;
     *                         {@code inventory.recipe.item.invalid} quando algum insumo não existe, está
     *                         inativo ou a quantidade por unidade é inválida.
     */
    public Recipe define(final UUID productId, final List<RecipeItemDraft> drafts, final Recipe existing) {
        requireProductExists(productId);

        final List<RecipeItem> items = new ArrayList<>();
        for (final RecipeItemDraft draft : drafts == null ? List.<RecipeItemDraft>of() : drafts) {
            items.add(toRecipeItem(draft));
        }

        if (existing != null) {
            existing.redefine(items);
            return existing;
        }
        return Recipe.define(productId, items);
    }

    private void requireProductExists(final UUID productId) {
        if (productId == null || !productExistence.exists(productId)) {
            throw DomainException.with(ErrorMessage.of(
                InventoryErrorCodes.INVENTORY_RECIPE_PRODUCT_NOT_FOUND,
                "Produto da ficha técnica não existe no catálogo.",
                "productId"));
        }
    }

    private RecipeItem toRecipeItem(final RecipeItemDraft draft) {
        final StockItemId stockItemId = StockItemId.of(draft.stockItemId());
        final Optional<StockItem> item = stockItemPersistence.findById(stockItemId);
        if (item.isEmpty() || item.get().getStatus() != StockItemStatus.ACTIVE) {
            throw itemInvalid("Insumo da ficha técnica não existe ou está inativo.");
        }
        return RecipeItem.of(stockItemId, quantityOf(draft.quantityPerUnit()));
    }

    private Quantity quantityOf(final BigDecimal raw) {
        if (raw == null || raw.signum() <= 0 || raw.scale() > MAX_SCALE) {
            throw itemInvalid("A quantidade por unidade deve ser maior que zero, com no máximo 3 casas decimais.");
        }
        return Quantity.of(raw);
    }

    private DomainException itemInvalid(final String message) {
        return DomainException.with(ErrorMessage.of(
            InventoryErrorCodes.INVENTORY_RECIPE_ITEM_INVALID, message, "items"));
    }

    /**
     * Item bruto (do request) de uma ficha técnica: insumo + quantidade por unidade do produto.
     */
    public record RecipeItemDraft(UUID stockItemId, BigDecimal quantityPerUnit) {
    }
}
