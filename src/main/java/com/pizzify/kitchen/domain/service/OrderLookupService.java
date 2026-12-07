package com.pizzify.kitchen.domain.service;

import com.pizzify.kitchen.domain.aggregate.TicketItemDraft;
import com.pizzify.kitchen.domain.enums.KitchenErrorCodes;
import com.pizzify.kitchen.domain.gateway.OrderLookupGateway;
import com.pizzify.kitchen.domain.gateway.view.OrderView;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.UUID;

/**
 * Resolve, na abertura da comanda, o pedido referenciado: ele deve existir e estar <b>em preparo</b>
 * ({@code PREPARING}) sobre a porta ACL — sem o domínio conhecer o contexto de Pedidos. Devolve as
 * linhas a copiar para o snapshot.
 */
public class OrderLookupService {

    private static final String PREPARING = "PREPARING";

    private final OrderLookupGateway orderLookup;

    public OrderLookupService(final OrderLookupGateway orderLookup) {
        this.orderLookup = orderLookup;
    }

    /**
     * Resolve um pedido existente e em preparo.
     *
     * @throws DomainException quando o pedido não existe ({@code kitchen.order.not_found}) ou não está
     *                         em preparo ({@code kitchen.order.not_preparing}).
     */
    public ResolvedOrder resolvePreparing(final UUID orderId) {
        final OrderView view = orderLookup.find(orderId)
            .orElseThrow(() -> DomainException.with(ErrorMessage.of(
                KitchenErrorCodes.KITCHEN_ORDER_NOT_FOUND, "Pedido não encontrado.", "orderId")));
        if (!PREPARING.equals(view.status())) {
            throw DomainException.with(ErrorMessage.of(
                KitchenErrorCodes.KITCHEN_ORDER_NOT_PREPARING, "Pedido não está em preparo.", "orderId"));
        }
        final var drafts = view.items().stream()
            .map(line -> new TicketItemDraft(line.productId(), line.productName(), line.quantity()))
            .toList();
        return new ResolvedOrder(drafts);
    }
}
