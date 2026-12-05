package com.pizzify.kitchen.domain.gateway;

import com.pizzify.kitchen.domain.gateway.view.OrderView;

import java.util.Optional;
import java.util.UUID;

/**
 * Porta ACL (entrada): resolve um pedido por id sem acoplar o domínio ao contexto de Pedidos.
 * Implementada na infraestrutura (sobre {@code OrderLookupFacade}). O domínio só conhece {@link OrderView}.
 */
public interface OrderLookupGateway {
    Optional<OrderView> find(UUID orderId);
}
