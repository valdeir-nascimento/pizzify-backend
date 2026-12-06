package com.pizzify.delivery.domain.gateway;

import com.pizzify.delivery.domain.gateway.view.OrderView;

import java.util.Optional;
import java.util.UUID;

/**
 * Porta ACL de entrada: lê o pedido referenciado (status, tipo, endereço e contato) como uma view própria
 * do {@code delivery}. Implementada na infraestrutura sobre a porta pública do {@code order} — o domínio
 * não conhece o contexto de Pedidos (DEL-INTEG-001).
 */
public interface OrderLookupGateway {
    Optional<OrderView> find(UUID orderId);
}
