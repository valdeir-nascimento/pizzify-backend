package com.pizzify.delivery.application.courier.register;

import com.pizzify.delivery.application.common.CourierRefusals;
import com.pizzify.delivery.application.common.CourierResponse;
import com.pizzify.delivery.domain.aggregate.Courier;
import com.pizzify.delivery.domain.gateway.CourierPersistenceGateway;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cadastra um entregador. As violações de validação do domínio são acumuladas no {@link Notification}
 * (sem {@code try/catch} de fluxo) e traduzidas por {@link CourierRefusals} para uma recusa explícita.
 */
@Service
@RequiredArgsConstructor
public class RegisterCourierUseCaseImpl implements RegisterCourierUseCase {

    private final CourierPersistenceGateway persistence;

    @Override
    @Transactional
    public Result<CourierResponse> execute(final RegisterCourierCommand command) {
        final Notification notification = Notification.create();

        final Courier courier = notification.validate(() -> Courier.register(command.name(), command.phone()));
        if (notification.hasErrors()) {
            return Result.failure(CourierRefusals.from(notification));
        }

        persistence.save(courier);
        return Result.success(CourierResponse.from(courier));
    }
}
