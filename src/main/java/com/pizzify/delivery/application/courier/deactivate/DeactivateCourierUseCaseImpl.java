package com.pizzify.delivery.application.courier.deactivate;

import com.pizzify.delivery.application.common.CourierRefusals;
import com.pizzify.delivery.application.common.CourierResponse;
import com.pizzify.delivery.domain.aggregate.Courier;
import com.pizzify.delivery.domain.aggregate.CourierId;
import com.pizzify.delivery.domain.gateway.CourierPersistenceGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Desativa um entregador (remoção lógica). Idempotente no domínio: desativar um já inativo não é erro.
 */
@Service
@RequiredArgsConstructor
public class DeactivateCourierUseCaseImpl implements DeactivateCourierUseCase {

    private final CourierPersistenceGateway persistence;

    @Override
    @Transactional
    public Result<CourierResponse> execute(final DeactivateCourierCommand command) {
        return persistence.findById(CourierId.of(command.id()))
            .map(courier -> {
                courier.deactivate();
                persistence.save(courier);
                return Result.success(CourierResponse.from(courier));
            })
            .orElseGet(() -> Result.failure(CourierRefusals.courierNotFound()));
    }
}
