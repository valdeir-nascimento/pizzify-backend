package com.pizzify.inventory.application.facade;

import com.pizzify.inventory.application.common.LowStockItemResponse;
import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.inventory.application.stockitem.retrieve.get.GetStockItemByIdQuery;
import com.pizzify.inventory.application.stockitem.retrieve.list.ListStockItemsQuery;
import com.pizzify.inventory.application.stockitem.retrieve.lowstock.ListLowStockQuery;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;

import java.util.List;

public interface StockItemQueryFacade {

    Result<StockItemResponse> getById(GetStockItemByIdQuery query);

    Result<PageResult<StockItemResponse>> list(ListStockItemsQuery query);

    Result<List<LowStockItemResponse>> listLowStock(ListLowStockQuery query);
}
