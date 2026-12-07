package com.pizzify.inventory.domain.aggregate;

import com.pizzify.inventory.domain.valueobject.Quantity;

import java.util.Objects;
import java.util.UUID;

/**
 * Linha do snapshot de consumo de um pedido. Sempre carrega o {@code productId}. É <b>consumida</b>
 * ({@code stockItemId} + {@code quantity}, {@code ignored = false}) ou <b>ignorada</b> ({@code stockItemId} e
 * {@code quantity} nulos, {@code ignored = true}, quando o produto não tinha ficha técnica). Imutável.
 */
public final class ConsumptionLine {

    private final UUID productId;
    private final StockItemId stockItemId;
    private final Quantity quantity;
    private final boolean ignored;

    private ConsumptionLine(
        final UUID productId, final StockItemId stockItemId, final Quantity quantity, final boolean ignored) {
        this.productId = productId;
        this.stockItemId = stockItemId;
        this.quantity = quantity;
        this.ignored = ignored;
    }

    public static ConsumptionLine consumed(final UUID productId, final StockItemId stockItemId, final Quantity quantity) {
        return new ConsumptionLine(productId, stockItemId, quantity, false);
    }

    public static ConsumptionLine ignored(final UUID productId) {
        return new ConsumptionLine(productId, null, null, true);
    }

    public UUID getProductId() {
        return productId;
    }

    public StockItemId getStockItemId() {
        return stockItemId;
    }

    public Quantity getQuantity() {
        return quantity;
    }

    public boolean isIgnored() {
        return ignored;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ConsumptionLine other)) {
            return false;
        }
        return ignored == other.ignored
            && Objects.equals(productId, other.productId)
            && Objects.equals(stockItemId, other.stockItemId)
            && Objects.equals(quantity, other.quantity);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId, stockItemId, quantity, ignored);
    }
}
