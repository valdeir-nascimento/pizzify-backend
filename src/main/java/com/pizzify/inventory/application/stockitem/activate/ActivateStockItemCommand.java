package com.pizzify.inventory.application.stockitem.activate;

import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record ActivateStockItemCommand(UUID id) implements Command<StockItemResponse> {
}
