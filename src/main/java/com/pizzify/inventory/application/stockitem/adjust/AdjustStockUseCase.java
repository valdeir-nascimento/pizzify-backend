package com.pizzify.inventory.application.stockitem.adjust;

import com.pizzify.inventory.application.common.StockMovementResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface AdjustStockUseCase extends CommandUseCase<AdjustStockCommand, StockMovementResponse> {
}
