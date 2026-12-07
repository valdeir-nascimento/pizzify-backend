package com.pizzify.inventory.application.stockitem.registermovement;

import com.pizzify.inventory.application.common.StockMovementResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface RegisterStockMovementUseCase
    extends CommandUseCase<RegisterStockMovementCommand, StockMovementResponse> {
}
