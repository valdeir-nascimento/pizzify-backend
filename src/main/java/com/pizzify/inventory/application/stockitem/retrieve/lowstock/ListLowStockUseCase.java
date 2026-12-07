package com.pizzify.inventory.application.stockitem.retrieve.lowstock;

import com.pizzify.inventory.application.common.LowStockItemResponse;
import com.pizzify.shared.application.QueryUseCase;

import java.util.List;

public interface ListLowStockUseCase extends QueryUseCase<ListLowStockQuery, List<LowStockItemResponse>> {
}
