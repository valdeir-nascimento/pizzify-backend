package com.pizzify.inventory.application.facade;

import com.pizzify.inventory.application.common.OrderConsumptionResponse;
import com.pizzify.inventory.application.consumption.register.RegisterOrderConsumptionCommand;
import com.pizzify.inventory.application.consumption.register.RegisterOrderConsumptionUseCase;
import com.pizzify.inventory.application.consumption.retrieve.getbyorder.GetConsumptionByOrderQuery;
import com.pizzify.inventory.application.consumption.retrieve.getbyorder.GetConsumptionByOrderUseCase;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderConsumptionFacadeApplicationService implements OrderConsumptionFacade {

    private final RegisterOrderConsumptionUseCase registerOrderConsumptionUseCase;
    private final GetConsumptionByOrderUseCase getConsumptionByOrderUseCase;

    @Override
    public Result<OrderConsumptionResponse> registerOrderConsumption(final RegisterOrderConsumptionCommand command) {
        return registerOrderConsumptionUseCase.execute(command);
    }

    @Override
    public Result<OrderConsumptionResponse> getConsumptionByOrder(final GetConsumptionByOrderQuery query) {
        return getConsumptionByOrderUseCase.execute(query);
    }
}
