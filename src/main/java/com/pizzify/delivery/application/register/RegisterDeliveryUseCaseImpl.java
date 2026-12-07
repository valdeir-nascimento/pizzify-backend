package com.pizzify.delivery.application.register;

import com.pizzify.delivery.application.common.DeliveryRefusals;
import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.delivery.domain.aggregate.Delivery;
import com.pizzify.delivery.domain.gateway.DeliveryPersistenceGateway;
import com.pizzify.delivery.domain.service.DeliveryUniquenessService;
import com.pizzify.delivery.domain.service.OrderLookupService;
import com.pizzify.delivery.domain.service.ResolvedOrder;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Registra a entrega de um pedido na fase de entrega. Verifica a unicidade (uma entrega por pedido) e
 * resolve o pedido (existe, tipo entrega, {@code OUT_FOR_DELIVERY}) sobre a ACL, sem {@code try/catch} de
 * fluxo: as recusas do domínio são absorvidas pelo {@link Notification} e traduzidas por
 * {@link DeliveryRefusals}. A unicidade é checada primeiro e isolada, para que
 * {@code delivery.already_exists} (CONFLICT 409) não se misture às recusas de validação do pedido (422).
 */
@Service
@RequiredArgsConstructor
public class RegisterDeliveryUseCaseImpl implements RegisterDeliveryUseCase {

    private final DeliveryPersistenceGateway persistence;
    private final OrderLookupService orderLookup;
    private final DeliveryUniquenessService uniqueness;

    @Override
    @Transactional
    public Result<DeliveryResponse> execute(final RegisterDeliveryCommand command) {
        final UUID orderId = command.orderId();
        final Notification notification = Notification.create();

        notification.validate(() -> {
            uniqueness.requireNoDeliveryFor(orderId);
            return orderId;
        });

        if (notification.hasErrors()) {
            return Result.failure(DeliveryRefusals.from(notification));
        }

        final ResolvedOrder resolved = notification.validate(() -> orderLookup.resolveForDelivery(orderId));
        if (notification.hasErrors()) {
            return Result.failure(DeliveryRefusals.from(notification));
        }

        final Delivery delivery = notification.validate(() ->
            Delivery.register(
                orderId,
                resolved.address(),
                resolved.contact()
            )
        );

        if (notification.hasErrors()) {
            return Result.failure(DeliveryRefusals.from(notification));
        }

        persistence.save(delivery);
        return Result.success(DeliveryResponse.from(delivery));
    }
}
