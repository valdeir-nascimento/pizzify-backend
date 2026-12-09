package com.pizzify.inventory.presentation.inventory.request;

import com.pizzify.inventory.application.stockitem.registermovement.RegisterStockMovementCommand;
import com.pizzify.inventory.domain.enums.MovementType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record RegisterMovementRequest(
    @NotNull(message = "O tipo de movimentação é obrigatório.")
    MovementType type,

    @NotNull(message = "A quantidade é obrigatória.")
    @Positive(message = "A quantidade deve ser positiva.")
    BigDecimal quantity,

    String reason) {

    public RegisterStockMovementCommand from(final UUID itemId) {
        return new RegisterStockMovementCommand(itemId, type, quantity, reason);
    }
}
