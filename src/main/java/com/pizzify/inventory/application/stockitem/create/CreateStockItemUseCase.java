package com.pizzify.inventory.application.stockitem.create;

import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface CreateStockItemUseCase extends CommandUseCase<CreateStockItemCommand, StockItemResponse> {
}
