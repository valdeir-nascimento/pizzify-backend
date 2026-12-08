package com.pizzify.delivery.infrastructure.acl;

import com.pizzify.delivery.domain.gateway.OrderLookupGateway;
import com.pizzify.delivery.domain.gateway.view.AddressView;
import com.pizzify.delivery.domain.gateway.view.ContactView;
import com.pizzify.delivery.domain.gateway.view.OrderView;
import com.pizzify.order.application.common.DeliveryAddressResponse;
import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.application.facade.OrderLookupFacade;
import com.pizzify.order.application.retrieve.get.GetOrderByIdQuery;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * ACL de entrada do {@code delivery}: lê o pedido pela porta pública do {@code order}
 * ({@link OrderLookupFacade}) e traduz o {@link OrderResponse} para a view própria {@link OrderView}
 * (status, tipo, snapshot de endereço + contato). O domínio do {@code delivery} não conhece tipos do
 * {@code order} (DEL-INTEG-001/002).
 */
@Component("deliveryOrderLookupAdapter")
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
        return Optional.of(new OrderView(
            order.status(),
            order.deliveryType(),
            toAddressView(order.deliveryAddress()),
            new ContactView(order.customerName(), order.customerPhone())));
    }

    private AddressView toAddressView(final DeliveryAddressResponse address) {
        if (address == null) {
            return null;
        }
        return new AddressView(
            address.street(),
            address.number(),
            address.complement(),
            address.district(),
            address.city(),
            address.state(),
            address.zipCode());
    }
}
