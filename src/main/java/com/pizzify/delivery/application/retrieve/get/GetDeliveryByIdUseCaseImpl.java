package com.pizzify.delivery.application.retrieve.get;

import com.pizzify.delivery.application.common.DeliveryRefusals;
import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.delivery.domain.aggregate.DeliveryId;
import com.pizzify.delivery.domain.gateway.DeliveryPersistenceGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetDeliveryByIdUseCaseImpl implements GetDeliveryByIdUseCase {

    private final DeliveryPersistenceGateway persistence;

    @Override
    @Transactional(readOnly = true)
    public Result<DeliveryResponse> execute(final GetDeliveryByIdQuery query) {
        return persistence.findById(DeliveryId.of(query.id()))
            .map(delivery -> Result.success(DeliveryResponse.from(delivery)))
            .orElseGet(() -> Result.failure(DeliveryRefusals.deliveryNotFound()));
    }
}
