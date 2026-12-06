package com.pizzify.delivery.domain.service;

import com.pizzify.delivery.domain.enums.DeliveryErrorCodes;
import com.pizzify.delivery.domain.gateway.OrderLookupGateway;
import com.pizzify.delivery.domain.gateway.view.OrderView;
import com.pizzify.delivery.domain.valueobject.CustomerContactSnapshot;
import com.pizzify.delivery.domain.valueobject.DeliveryAddressSnapshot;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.UUID;

/**
 * Resolve, no registro da entrega, o pedido referenciado: ele deve existir, ser do tipo entrega
 * ({@code DELIVERY}) e estar na fase de entrega ({@code OUT_FOR_DELIVERY}) sobre a porta ACL — sem o
 * domínio conhecer o contexto de Pedidos. Devolve o snapshot (endereço + contato) a copiar.
 */
public class OrderLookupService {

    private static final String DELIVERY_TYPE = "DELIVERY";
    private static final String OUT_FOR_DELIVERY = "OUT_FOR_DELIVERY";

    private final OrderLookupGateway orderLookup;

    public OrderLookupService(final OrderLookupGateway orderLookup) {
        this.orderLookup = orderLookup;
    }

    /**
     * Resolve um pedido existente, do tipo entrega e na fase de entrega.
     *
     * @throws DomainException quando o pedido não existe ({@code delivery.order.not_found}), não é do tipo
     *                         entrega ({@code delivery.order.not_delivery_type}) ou não está na fase de
     *                         entrega ({@code delivery.order.not_ready_for_delivery}).
     */
    public ResolvedOrder resolveForDelivery(final UUID orderId) {
        final OrderView view = orderLookup.find(orderId)
            .orElseThrow(() -> DomainException.with(ErrorMessage.of(
                DeliveryErrorCodes.DELIVERY_ORDER_NOT_FOUND, "Pedido não encontrado.", "orderId")));
        if (!DELIVERY_TYPE.equals(view.deliveryType())) {
            throw DomainException.with(ErrorMessage.of(
                DeliveryErrorCodes.DELIVERY_ORDER_NOT_DELIVERY_TYPE, "Pedido não é do tipo entrega.", "orderId"));
        }
        if (!OUT_FOR_DELIVERY.equals(view.status())) {
            throw DomainException.with(ErrorMessage.of(
                DeliveryErrorCodes.DELIVERY_ORDER_NOT_READY_FOR_DELIVERY,
                "Pedido não está na fase de entrega.", "orderId"));
        }
        return new ResolvedOrder(
            DeliveryAddressSnapshot.of(view.address()),
            CustomerContactSnapshot.of(view.contact())
        );
    }
}
