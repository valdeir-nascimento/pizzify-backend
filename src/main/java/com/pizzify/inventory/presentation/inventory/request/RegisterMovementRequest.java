package com.pizzify.inventory.presentation.inventory.request;

import com.pizzify.inventory.application.stockitem.registermovement.RegisterStockMovementCommand;
import com.pizzify.inventory.domain.enums.MovementType;

import java.math.BigDecimal;
import java.util.UUID;

public record RegisterMovementRequest(
    MovementType type,
    BigDecimal quantity,
    String reason) {

    public RegisterStockMovementCommand from(final UUID itemId) {
        return new RegisterStockMovementCommand(itemId, type, quantity, reason);
    }
}
