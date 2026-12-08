package com.pizzify.kitchen.infrastructure.acl;

import com.pizzify.kitchen.domain.gateway.OrderLookupGateway;
import com.pizzify.kitchen.domain.gateway.view.OrderLineView;
import com.pizzify.kitchen.domain.gateway.view.OrderView;
import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.application.facade.OrderLookupFacade;
import com.pizzify.order.application.retrieve.get.GetOrderByIdQuery;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component("kitchenOrderLookupAdapter")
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
        final List<OrderLineView> items = order.items().stream()
            .map(item -> new OrderLineView(item.productId(), item.productName(), item.quantity()))
            .toList();
        return Optional.of(new OrderView(order.status(), items));
    }
}
