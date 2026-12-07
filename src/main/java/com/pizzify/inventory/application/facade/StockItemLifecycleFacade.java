package com.pizzify.inventory.application.facade;

import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.inventory.application.stockitem.activate.ActivateStockItemCommand;
import com.pizzify.inventory.application.stockitem.deactivate.DeactivateStockItemCommand;
import com.pizzify.shared.application.Result;

public interface StockItemLifecycleFacade {

    Result<StockItemResponse> activate(ActivateStockItemCommand command);

    Result<StockItemResponse> deactivate(DeactivateStockItemCommand command);
}
