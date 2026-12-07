package com.pizzify.inventory.application.common;

import com.pizzify.inventory.domain.aggregate.StockItem;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record StockItemResponse(
    UUID id,
    String name,
    String unitOfMeasure,
    BigDecimal currentQuantity,
    BigDecimal minimumQuantity,
    boolean belowMinimum,
    String status,
    Instant createdAt,
    Instant updatedAt
) {

    public static StockItemResponse from(final StockItem item) {
        return new StockItemResponse(
            item.getId().getValue(),
            item.getName(),
            item.getUnitOfMeasure().name(),
            item.getCurrentQuantity().amount(),
            item.getMinimumQuantity().amount(),
            item.isBelowMinimum(),
            item.getStatus().name(),
            item.getCreatedAt(),
            item.getUpdatedAt()
        );
    }
}
