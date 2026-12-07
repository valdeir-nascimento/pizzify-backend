package com.pizzify.kitchen.domain.gateway.view;

import java.util.List;

/**
 * Projeção do pedido trazida pela ACL para a abertura da comanda: o status (o {@code OrderStatus.name()}
 * do pedido, para verificar se está em preparo) e as linhas a produzir. O domínio da cozinha não conhece
 * o agregado de {@code order}; só esta view.
 */
public record OrderView(String status, List<OrderLineView> items) {
}
