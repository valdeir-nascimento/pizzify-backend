package com.pizzify.promotion.domain.gateway;

import com.pizzify.promotion.domain.gateway.view.OrderView;

import java.util.Optional;
import java.util.UUID;

/**
 * Porta de leitura do pedido (contexto {@code order} 005), implementada pela ACL de entrada. Devolve
 * vazio quando o pedido não existe; uma falha técnica da origem propaga como exceção
 * (PROMO-ACL-FAIL-001).
 */
public interface OrderLookupGateway {

    Optional<OrderView> find(UUID orderId);
}
