package com.pizzify.inventory.application.stockitem.update;

import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.inventory.domain.enums.UnitOfMeasure;
import com.pizzify.shared.application.Command;

import java.math.BigDecimal;
import java.util.UUID;

public record UpdateStockItemCommand(
    UUID id,
    String name,
    UnitOfMeasure unitOfMeasure,
    BigDecimal minimumQuantity
) implements Command<StockItemResponse> {
}
