package com.pizzify.inventory.domain.aggregate;

import com.pizzify.inventory.domain.valueobject.Quantity;

import java.util.Objects;

/**
 * Item da ficha técnica: um insumo e a quantidade consumida por unidade do produto. Imutável; a regra
 * {@code quantityPerUnit > 0} e a ausência de insumo repetido são verificadas pelo {@code RecipeValidator} no
 * nível do agregado {@link Recipe} (acumulação por ficha). Igualdade por valor.
 */
public final class RecipeItem {

    private final StockItemId stockItemId;
    private final Quantity quantityPerUnit;

    private RecipeItem(final StockItemId stockItemId, final Quantity quantityPerUnit) {
        this.stockItemId = stockItemId;
        this.quantityPerUnit = quantityPerUnit;
    }

    public static RecipeItem of(final StockItemId stockItemId, final Quantity quantityPerUnit) {
        return new RecipeItem(stockItemId, quantityPerUnit);
    }

    public StockItemId getStockItemId() {
        return stockItemId;
    }

    public Quantity getQuantityPerUnit() {
        return quantityPerUnit;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RecipeItem other)) {
            return false;
        }
        return Objects.equals(stockItemId, other.stockItemId)
            && Objects.equals(quantityPerUnit, other.quantityPerUnit);
    }

    @Override
    public int hashCode() {
        return Objects.hash(stockItemId, quantityPerUnit);
    }
}
