package com.pizzify.notification.domain.gateway;

import com.pizzify.notification.domain.gateway.view.OrderRef;

import java.util.Optional;
import java.util.UUID;

/**
 * Porta ACL de leitura do pedido (contexto {@code order}, 005). Implementada na infraestrutura
 * ({@code OrderLookupAdapter} → {@code OrderLookupFacade.getById}); o domínio do {@code notification} não
 * conhece tipos do {@code order}. Vazio quando o pedido não existe (NOT-INTEG-001).
 */
public interface OrderLookupGateway {

    Optional<OrderRef> find(UUID orderId);
}
