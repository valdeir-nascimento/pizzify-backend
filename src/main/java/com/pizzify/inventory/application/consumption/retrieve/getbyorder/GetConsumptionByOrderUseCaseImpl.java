package com.pizzify.inventory.application.consumption.retrieve.getbyorder;

import com.pizzify.inventory.application.common.InventoryRefusals;
import com.pizzify.inventory.application.common.OrderConsumptionResponse;
import com.pizzify.inventory.domain.gateway.OrderConsumptionPersistenceGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetConsumptionByOrderUseCaseImpl implements GetConsumptionByOrderUseCase {

    private final OrderConsumptionPersistenceGateway consumptionPersistence;

    @Override
    @Transactional(readOnly = true)
    public Result<OrderConsumptionResponse> execute(final GetConsumptionByOrderQuery query) {
        return consumptionPersistence.findByOrderId(query.orderId())
            .map(consumption -> Result.success(OrderConsumptionResponse.from(consumption)))
            .orElseGet(() -> Result.failure(InventoryRefusals.consumptionNotFound()));
    }
}
