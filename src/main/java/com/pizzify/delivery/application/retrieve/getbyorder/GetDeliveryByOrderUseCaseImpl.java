package com.pizzify.delivery.application.retrieve.getbyorder;

import com.pizzify.delivery.application.common.DeliveryRefusals;
import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.delivery.domain.gateway.DeliveryPersistenceGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetDeliveryByOrderUseCaseImpl implements GetDeliveryByOrderUseCase {

    private final DeliveryPersistenceGateway persistence;

    @Override
    @Transactional(readOnly = true)
    public Result<DeliveryResponse> execute(final GetDeliveryByOrderQuery query) {
        return persistence.findByOrderId(query.orderId())
            .map(delivery -> Result.success(DeliveryResponse.from(delivery)))
            .orElseGet(() -> Result.failure(DeliveryRefusals.deliveryNotFound()));
    }
}
