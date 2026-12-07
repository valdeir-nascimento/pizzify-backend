package com.pizzify.inventory.presentation.inventory.request;

import com.pizzify.inventory.application.stockitem.update.UpdateStockItemCommand;
import com.pizzify.inventory.domain.enums.UnitOfMeasure;

import java.math.BigDecimal;
import java.util.UUID;

public record UpdateStockItemRequest(
    String name,
    UnitOfMeasure unitOfMeasure,
    BigDecimal minimumQuantity) {

    public UpdateStockItemCommand from(final UUID id) {
        return new UpdateStockItemCommand(id, name, unitOfMeasure, minimumQuantity);
    }
}
