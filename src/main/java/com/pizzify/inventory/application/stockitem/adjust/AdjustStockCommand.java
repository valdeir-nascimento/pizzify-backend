package com.pizzify.inventory.application.stockitem.adjust;

import com.pizzify.inventory.application.common.StockMovementResponse;
import com.pizzify.shared.application.Command;

import java.math.BigDecimal;
import java.util.UUID;

public record AdjustStockCommand(
    UUID itemId,
    BigDecimal countedQuantity,
    String reason) implements Command<StockMovementResponse> {
}
