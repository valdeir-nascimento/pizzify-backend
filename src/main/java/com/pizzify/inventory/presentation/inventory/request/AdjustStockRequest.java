package com.pizzify.inventory.presentation.inventory.request;

import com.pizzify.inventory.application.stockitem.adjust.AdjustStockCommand;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.UUID;

public record AdjustStockRequest(
    @NotNull(message = "A quantidade contada é obrigatória.")
    @PositiveOrZero(message = "A quantidade contada não pode ser negativa.")
    BigDecimal countedQuantity,

    String reason) {

    public AdjustStockCommand from(final UUID itemId) {
        return new AdjustStockCommand(itemId, countedQuantity, reason);
    }
}
