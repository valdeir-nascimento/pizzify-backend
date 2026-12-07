package com.pizzify.inventory.application.stockitem.retrieve.lowstock;

import com.pizzify.inventory.application.common.LowStockItemResponse;
import com.pizzify.shared.application.Query;

import java.util.List;

public record ListLowStockQuery() implements Query<List<LowStockItemResponse>> {
}
