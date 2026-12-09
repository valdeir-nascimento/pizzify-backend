package com.pizzify.inventory.domain.aggregate;

import com.pizzify.inventory.domain.enums.MovementType;
import com.pizzify.inventory.domain.valueobject.Quantity;

import java.time.Instant;
import java.util.UUID;

public final class StockMovementBuilder {

    private StockMovementId id;
    private StockItemId stockItemId;
    private MovementType type;
    private Quantity quantity;
    private String reason;
    private UUID orderId;
    private UUID productId;
    private Instant occurredAt;

    StockMovementBuilder() {
    }

    public StockMovementBuilder id(final StockMovementId id) {
        this.id = id;
        return this;
    }

    public StockMovementBuilder stockItemId(final StockItemId stockItemId) {
        this.stockItemId = stockItemId;
        return this;
    }

    public StockMovementBuilder type(final MovementType type) {
        this.type = type;
        return this;
    }

    public StockMovementBuilder quantity(final Quantity quantity) {
        this.quantity = quantity;
        return this;
    }

    public StockMovementBuilder reason(final String reason) {
        this.reason = reason;
        return this;
    }

    public StockMovementBuilder orderId(final UUID orderId) {
        this.orderId = orderId;
        return this;
    }

    public StockMovementBuilder productId(final UUID productId) {
        this.productId = productId;
        return this;
    }

    public StockMovementBuilder occurredAt(final Instant occurredAt) {
        this.occurredAt = occurredAt;
        return this;
    }

    public StockMovement build() {
        return new StockMovement(
            id,
            stockItemId,
            type,
            quantity,
            reason,
            orderId,
            productId,
            occurredAt
        );
    }
}
