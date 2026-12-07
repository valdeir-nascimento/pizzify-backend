package com.pizzify.inventory.application.stockitem.create;

import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.inventory.domain.enums.UnitOfMeasure;
import com.pizzify.shared.application.Command;

import java.math.BigDecimal;

public record CreateStockItemCommand(
    String name,
    UnitOfMeasure unitOfMeasure,
    BigDecimal minimumQuantity
) implements Command<StockItemResponse> {
}
