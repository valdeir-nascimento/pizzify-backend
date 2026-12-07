package com.pizzify.inventory.application.facade;

import com.pizzify.inventory.application.common.StockMovementResponse;
import com.pizzify.inventory.application.movement.list.ListMovementsQuery;
import com.pizzify.inventory.application.stockitem.adjust.AdjustStockCommand;
import com.pizzify.inventory.application.stockitem.registermovement.RegisterStockMovementCommand;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;

public interface StockMovementFacade {
    Result<StockMovementResponse> registerMovement(RegisterStockMovementCommand command);

    Result<StockMovementResponse> adjust(AdjustStockCommand command);

    Result<PageResult<StockMovementResponse>> listMovements(ListMovementsQuery query);
}
