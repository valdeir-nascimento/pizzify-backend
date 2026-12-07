package com.pizzify.delivery.application.fail;

import com.pizzify.delivery.application.common.DeliveryRefusals;
import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.delivery.domain.aggregate.Delivery;
import com.pizzify.delivery.domain.aggregate.DeliveryId;
import com.pizzify.delivery.domain.gateway.DeliveryPersistenceGateway;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registra uma tentativa de entrega mal-sucedida ({@code EN_ROUTE → FAILED}, com motivo). Não emite sinal
 * de conclusão; a entrega fica reespacháve via {@code DispatchDeliveryUseCase}.
 */
@Service
@RequiredArgsConstructor
public class FailDeliveryUseCaseImpl implements FailDeliveryUseCase {

    private final DeliveryPersistenceGateway persistence;

    @Override
    @Transactional
    public Result<DeliveryResponse> execute(final FailDeliveryCommand command) {
        return persistence.findById(DeliveryId.of(command.id()))
            .map(delivery -> fail(delivery, command.reason()))
            .orElseGet(() -> Result.failure(DeliveryRefusals.deliveryNotFound()));
    }

    private Result<DeliveryResponse> fail(final Delivery delivery, final String reason) {
        final Notification notification = Notification.create();
        notification.validate(() -> {
            delivery.fail(reason);
            return delivery;
        });
        if (notification.hasErrors()) {
            return Result.failure(DeliveryRefusals.from(notification));
        }
        persistence.save(delivery);
        return Result.success(DeliveryResponse.from(delivery));
    }
}
