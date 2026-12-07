package com.pizzify.delivery.application.dispatch;

import com.pizzify.delivery.application.common.DeliveryRefusals;
import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.delivery.domain.aggregate.Delivery;
import com.pizzify.delivery.domain.aggregate.DeliveryId;
import com.pizzify.delivery.domain.gateway.DeliveryPersistenceGateway;
import com.pizzify.delivery.domain.service.CourierAssignmentService;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Despacha (ou reespacha) uma entrega: atribui um entregador ativo e leva a {@code EN_ROUTE}. Serve tanto
 * o despacho (a partir de {@code AWAITING_DISPATCH}) quanto o reespacho (a partir de {@code FAILED}).
 */
@Service
@RequiredArgsConstructor
public class DispatchDeliveryUseCaseImpl implements DispatchDeliveryUseCase {

    private final DeliveryPersistenceGateway persistence;
    private final CourierAssignmentService courierAssignment;

    @Override
    @Transactional
    public Result<DeliveryResponse> execute(final DispatchDeliveryCommand command) {
        return persistence.findById(DeliveryId.of(command.id()))
            .map(delivery -> dispatch(delivery, command.courierId()))
            .orElseGet(() -> Result.failure(DeliveryRefusals.deliveryNotFound()));
    }

    private Result<DeliveryResponse> dispatch(final Delivery delivery, final UUID courierId) {
        final Notification notification = Notification.create();
        notification.validate(() -> {
            courierAssignment.requireActiveCourier(courierId);
            delivery.dispatch(courierId);
            return delivery;
        });
        if (notification.hasErrors()) {
            return Result.failure(DeliveryRefusals.from(notification));
        }
        persistence.save(delivery);
        return Result.success(DeliveryResponse.from(delivery));
    }
}
