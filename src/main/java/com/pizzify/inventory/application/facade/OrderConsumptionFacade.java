package com.pizzify.inventory.application.facade;

import com.pizzify.inventory.application.common.OrderConsumptionResponse;
import com.pizzify.inventory.application.consumption.register.RegisterOrderConsumptionCommand;
import com.pizzify.inventory.application.consumption.retrieve.getbyorder.GetConsumptionByOrderQuery;
import com.pizzify.shared.application.Result;

public interface OrderConsumptionFacade {

    Result<OrderConsumptionResponse> registerOrderConsumption(RegisterOrderConsumptionCommand command);

    Result<OrderConsumptionResponse> getConsumptionByOrder(GetConsumptionByOrderQuery query);
}
