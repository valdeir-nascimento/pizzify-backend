package com.pizzify.inventory.application.consumption.retrieve.getbyorder;

import com.pizzify.inventory.application.common.OrderConsumptionResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetConsumptionByOrderUseCase
    extends QueryUseCase<GetConsumptionByOrderQuery, OrderConsumptionResponse> {
}
