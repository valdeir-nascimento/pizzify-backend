package com.pizzify.inventory.application.stockitem.registermovement;

import com.pizzify.inventory.application.common.StockMovementResponse;
import com.pizzify.inventory.domain.enums.MovementType;
import com.pizzify.shared.application.Command;

import java.math.BigDecimal;
import java.util.UUID;

public record RegisterStockMovementCommand(
    UUID itemId,
    MovementType type,
    BigDecimal quantity,
    String reason) implements Command<StockMovementResponse> {
}
