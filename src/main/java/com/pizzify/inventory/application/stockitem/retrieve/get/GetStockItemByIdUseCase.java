package com.pizzify.inventory.application.stockitem.retrieve.get;

import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetStockItemByIdUseCase extends QueryUseCase<GetStockItemByIdQuery, StockItemResponse> {
}
