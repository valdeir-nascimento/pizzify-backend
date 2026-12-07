package com.pizzify.inventory.application.consumption.register;

import com.pizzify.inventory.application.common.OrderConsumptionResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface RegisterOrderConsumptionUseCase
    extends CommandUseCase<RegisterOrderConsumptionCommand, OrderConsumptionResponse> {
}
