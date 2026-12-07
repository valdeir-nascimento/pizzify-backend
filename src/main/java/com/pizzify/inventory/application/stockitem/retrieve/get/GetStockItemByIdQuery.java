package com.pizzify.inventory.application.stockitem.retrieve.get;

import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.shared.application.Query;

import java.util.UUID;

public record GetStockItemByIdQuery(UUID id) implements Query<StockItemResponse> {
}
