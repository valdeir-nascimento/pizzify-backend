package com.pizzify.inventory.application.stockitem.deactivate;

import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record DeactivateStockItemCommand(UUID id) implements Command<StockItemResponse> {
}
