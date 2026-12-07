package com.pizzify.payment.infrastructure.acl;

import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.application.facade.OrderLookupFacade;
import com.pizzify.order.application.retrieve.get.GetOrderByIdQuery;
import com.pizzify.payment.domain.gateway.OrderLookupGateway;
import com.pizzify.payment.domain.gateway.view.OrderView;
import com.pizzify.payment.domain.valueobject.Money;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * ACL de entrada do {@code payment}: lê o pedido pela porta pública do {@code order}
 * ({@link OrderLookupFacade}) e traduz o {@link OrderResponse} para a view própria {@link OrderView}
 * (total + status). O domínio do {@code payment} não conhece tipos do {@code order} (PAY-INTEG-001). Nome
 * explícito do bean para não colidir com os homônimos de {@code promotion}/{@code kitchen}/{@code delivery}.
 */
@Component("paymentOrderLookupAdapter")
@RequiredArgsConstructor
public class OrderLookupAdapter implements OrderLookupGateway {

    private final OrderLookupFacade orderLookup;

    @Override
    public Optional<OrderView> find(final UUID orderId) {
        final Result<OrderResponse> result = orderLookup.getById(new GetOrderByIdQuery(orderId));
        if (result.isFailure()) {
            return Optional.empty();
        }
        final OrderResponse order = result.value();
        return Optional.of(new OrderView(order.id(), Money.ofTrusted(order.total()), order.status()));
    }
}
