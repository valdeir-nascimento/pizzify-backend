package com.pizzify.inventory.infrastructure.acl;

import com.pizzify.inventory.domain.gateway.OrderItemsGateway;
import com.pizzify.inventory.domain.gateway.view.OrderItemsView;
import com.pizzify.inventory.domain.gateway.view.OrderLineView;
import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.application.facade.OrderLookupFacade;
import com.pizzify.order.application.retrieve.get.GetOrderByIdQuery;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * ACL de ENTRADA do {@code inventory} para o pedido: lê os itens pela porta pública
 * {@link OrderLookupFacade} e traduz para a {@link OrderItemsView} na linguagem do {@code inventory}. Único
 * ponto do contexto que conhece o {@code order}; não toca o agregado alheio. {@code Result.failure} (pedido
 * inexistente) → {@link Optional#empty()}.
 */
@Component("inventoryOrderItemsLookupAdapter")
@RequiredArgsConstructor
public class OrderItemsLookupAdapter implements OrderItemsGateway {

    private final OrderLookupFacade orderLookupFacade;

    @Override
    public Optional<OrderItemsView> find(final UUID orderId) {
        if (orderId == null) {
            return Optional.empty();
        }
        final Result<OrderResponse> result = orderLookupFacade.getById(new GetOrderByIdQuery(orderId));
        if (!result.isSuccess()) {
            return Optional.empty();
        }
        final OrderResponse order = result.value();
        final List<OrderLineView> lines = order.items().stream()
            .map(item -> new OrderLineView(item.productId(), item.quantity()))
            .toList();
        return Optional.of(new OrderItemsView(order.id(), order.status(), lines));
    }
}
