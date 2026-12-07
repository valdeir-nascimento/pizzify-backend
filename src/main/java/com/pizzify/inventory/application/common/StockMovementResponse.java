package com.pizzify.inventory.application.common;

import com.pizzify.inventory.domain.aggregate.StockMovement;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record StockMovementResponse(
    UUID id,
    UUID stockItemId,
    String type,
    BigDecimal quantity,
    String reason,
    UUID orderId,
    UUID productId,
    Instant occurredAt
) {

    public static StockMovementResponse from(final StockMovement movement) {
        return new StockMovementResponse(
            movement.getId().getValue(),
            movement.getStockItemId().getValue(),
            movement.getType().name(),
            movement.getQuantity().amount(),
            movement.getReason(),
            movement.getOrderId(),
            movement.getProductId(),
            movement.getOccurredAt());
    }
}
