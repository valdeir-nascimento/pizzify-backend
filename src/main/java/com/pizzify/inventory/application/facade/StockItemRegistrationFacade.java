package com.pizzify.inventory.application.facade;

import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.inventory.application.stockitem.create.CreateStockItemCommand;
import com.pizzify.inventory.application.stockitem.update.UpdateStockItemCommand;
import com.pizzify.shared.application.Result;

public interface StockItemRegistrationFacade {
    Result<StockItemResponse> create(CreateStockItemCommand command);

    Result<StockItemResponse> update(UpdateStockItemCommand command);
}
