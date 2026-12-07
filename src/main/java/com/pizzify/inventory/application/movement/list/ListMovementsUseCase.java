package com.pizzify.inventory.application.movement.list;

import com.pizzify.inventory.application.common.StockMovementResponse;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.QueryUseCase;

public interface ListMovementsUseCase extends QueryUseCase<ListMovementsQuery, PageResult<StockMovementResponse>> {
}
