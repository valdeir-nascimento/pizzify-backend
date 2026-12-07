package com.pizzify.inventory.presentation.inventory.request;

import com.pizzify.inventory.application.stockitem.adjust.AdjustStockCommand;

import java.math.BigDecimal;
import java.util.UUID;

public record AdjustStockRequest(
    BigDecimal countedQuantity,
    String reason) {

    public AdjustStockCommand from(final UUID itemId) {
        return new AdjustStockCommand(itemId, countedQuantity, reason);
    }
}
