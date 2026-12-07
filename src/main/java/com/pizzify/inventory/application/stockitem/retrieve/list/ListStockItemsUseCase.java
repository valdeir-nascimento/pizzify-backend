package com.pizzify.inventory.application.stockitem.retrieve.list;

import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.QueryUseCase;

public interface ListStockItemsUseCase extends QueryUseCase<ListStockItemsQuery, PageResult<StockItemResponse>> {
}
