package com.pizzify.notification.infrastructure.acl;

import com.pizzify.notification.domain.gateway.OrderLookupGateway;
import com.pizzify.notification.domain.gateway.view.OrderRef;
import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.application.facade.OrderLookupFacade;
import com.pizzify.order.application.retrieve.get.GetOrderByIdQuery;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * ACL de entrada do {@code notification}: lê o pedido pela porta pública do {@code order}
 * ({@link OrderLookupFacade}) e traduz o {@link OrderResponse} para a view própria {@link OrderRef}
 * (id + cliente). O domínio do {@code notification} não conhece tipos do {@code order} (NOT-INTEG-001).
 * Nome explícito do bean para não colidir com os homônimos de outros contextos.
 */
@Component("notificationOrderLookupAdapter")
@RequiredArgsConstructor
public class OrderLookupAdapter implements OrderLookupGateway {

    private final OrderLookupFacade orderLookup;

    @Override
    public Optional<OrderRef> find(final UUID orderId) {
        final Result<OrderResponse> result = orderLookup.getById(new GetOrderByIdQuery(orderId));
        if (result.isFailure()) {
            return Optional.empty();
        }
        final OrderResponse order = result.value();
        return Optional.of(new OrderRef(order.id(), order.customerId()));
    }
}
