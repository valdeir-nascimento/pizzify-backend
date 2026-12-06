package com.pizzify.delivery.application.courier.get;

import com.pizzify.delivery.application.common.CourierRefusals;
import com.pizzify.delivery.application.common.CourierResponse;
import com.pizzify.delivery.domain.aggregate.CourierId;
import com.pizzify.delivery.domain.gateway.CourierPersistenceGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetCourierByIdUseCaseImpl implements GetCourierByIdUseCase {

    private final CourierPersistenceGateway persistence;

    @Override
    @Transactional(readOnly = true)
    public Result<CourierResponse> execute(final GetCourierByIdQuery query) {
        return persistence.findById(CourierId.of(query.id()))
            .map(courier -> Result.success(CourierResponse.from(courier)))
            .orElseGet(() -> Result.failure(CourierRefusals.courierNotFound()));
    }
}
