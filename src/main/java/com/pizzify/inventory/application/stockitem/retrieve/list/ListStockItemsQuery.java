package com.pizzify.inventory.application.stockitem.retrieve.list;

import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.inventory.domain.enums.StockItemStatus;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Query;

public record ListStockItemsQuery(int page, int size, StockItemStatus status, String name)
    implements Query<PageResult<StockItemResponse>> {
}
