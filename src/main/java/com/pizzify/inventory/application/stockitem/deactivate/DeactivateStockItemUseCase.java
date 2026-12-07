package com.pizzify.inventory.application.stockitem.deactivate;

import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface DeactivateStockItemUseCase extends CommandUseCase<DeactivateStockItemCommand, StockItemResponse> {
}
