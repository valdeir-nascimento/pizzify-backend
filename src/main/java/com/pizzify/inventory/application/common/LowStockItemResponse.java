package com.pizzify.inventory.application.common;

import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.valueobject.Quantity;

import java.math.BigDecimal;
import java.util.UUID;

public record LowStockItemResponse(
    UUID id,
    String name,
    String unitOfMeasure,
    BigDecimal currentQuantity,
    BigDecimal minimumQuantity,
    BigDecimal missingToMinimum,
    boolean rupture,
    String status
) {

    public static LowStockItemResponse from(final StockItem item) {
        final Quantity current = item.getCurrentQuantity();
        final Quantity minimum = item.getMinimumQuantity();
        final Quantity missing = minimum.subtract(current);
        final BigDecimal missingToMinimum = missing.isNegative() ? Quantity.ZERO.amount() : missing.amount();
        final boolean rupture = !current.isPositive();
        return new LowStockItemResponse(
            item.getId().getValue(),
            item.getName(),
            item.getUnitOfMeasure().name(),
            current.amount(),
            minimum.amount(),
            missingToMinimum,
            rupture,
            item.getStatus().name()
        );
    }
}
