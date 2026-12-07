package com.pizzify.inventory.presentation.inventory.request;

import com.pizzify.inventory.application.stockitem.create.CreateStockItemCommand;
import com.pizzify.inventory.domain.enums.UnitOfMeasure;

import java.math.BigDecimal;

public record CreateStockItemRequest(
    String name,
    UnitOfMeasure unitOfMeasure,
    BigDecimal minimumQuantity) {

    public CreateStockItemCommand from() {
        return new CreateStockItemCommand(name, unitOfMeasure, minimumQuantity);
    }
}
