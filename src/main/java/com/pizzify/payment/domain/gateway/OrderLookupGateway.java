package com.pizzify.payment.domain.gateway;

import com.pizzify.payment.domain.gateway.view.OrderView;

import java.util.Optional;
import java.util.UUID;

/**
 * Porta ACL de leitura do pedido (contexto {@code order}, 005). Implementada na infraestrutura
 * ({@code OrderLookupAdapter} → {@code OrderLookupFacade.getById}); o domínio do {@code payment} não
 * conhece tipos do {@code order}. Vazio quando o pedido não existe.
 */
public interface OrderLookupGateway {

    Optional<OrderView> find(UUID orderId);
}
