package com.pizzify.kitchen.infrastructure.acl;

import com.pizzify.kitchen.domain.gateway.OrderLookupGateway;
import com.pizzify.kitchen.domain.gateway.view.OrderLineView;
import com.pizzify.kitchen.domain.gateway.view.OrderView;
import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.application.facade.OrderFacade;
import com.pizzify.order.application.get.GetOrderByIdQuery;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * ACL de entrada: resolve o pedido pela porta pública do contexto {@code order} ({@code OrderFacade})
 * e o traduz para a {@link OrderView} do domínio da cozinha (KIT-INTEG-001). Nunca expõe o agregado
 * de {@code order} ao domínio da cozinha.
 */
@Component
@RequiredArgsConstructor
public class OrderLookupAdapter implements OrderLookupGateway {

    private final OrderFacade orderFacade;

    @Override
    public Optional<OrderView> find(final UUID orderId) {
        final Result<OrderResponse> result = orderFacade.getById(new GetOrderByIdQuery(orderId));
        if (result.isFailure()) {
            return Optional.empty();
        }
        final OrderResponse order = result.value();
        final List<OrderLineView> items = order.items().stream()
            .map(item -> new OrderLineView(item.productId(), item.productName(), item.quantity()))
            .toList();
        return Optional.of(new OrderView(order.status(), items));
    }
}
