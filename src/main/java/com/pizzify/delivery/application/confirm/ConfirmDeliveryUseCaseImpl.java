package com.pizzify.delivery.application.confirm;

import com.pizzify.delivery.application.common.DeliveryRefusals;
import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.delivery.domain.aggregate.Delivery;
import com.pizzify.delivery.domain.aggregate.DeliveryId;
import com.pizzify.delivery.domain.event.DeliveryCompletedEvent;
import com.pizzify.delivery.domain.gateway.DeliveryPersistenceGateway;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Confirma a conclusão da entrega ({@code EN_ROUTE → DELIVERED}) e publica {@link DeliveryCompletedEvent}
 * para que o avanço do pedido seja emitido pela fronteira <b>após</b> o commit (best-effort, DEL-SIG-001).
 */
@Service
@RequiredArgsConstructor
public class ConfirmDeliveryUseCaseImpl implements ConfirmDeliveryUseCase {

    private final DeliveryPersistenceGateway persistence;
    private final ApplicationEventPublisher events;

    @Override
    @Transactional
    public Result<DeliveryResponse> execute(final ConfirmDeliveryCommand command) {
        return persistence.findById(DeliveryId.of(command.id()))
            .map(this::confirm)
            .orElseGet(() -> Result.failure(DeliveryRefusals.deliveryNotFound()));
    }

    private Result<DeliveryResponse> confirm(final Delivery delivery) {
        final Notification notification = Notification.create();

        notification.validate(() -> {
            delivery.confirmDelivery();
            return delivery;
        });

        if (notification.hasErrors()) {
            return Result.failure(DeliveryRefusals.from(notification));
        }

        persistence.save(delivery);
        events.publishEvent(new DeliveryCompletedEvent(delivery.getOrderId()));
        return Result.success(DeliveryResponse.from(delivery));
    }
}
