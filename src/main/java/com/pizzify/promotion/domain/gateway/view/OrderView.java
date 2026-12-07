package com.pizzify.promotion.domain.gateway.view;

import com.pizzify.promotion.domain.valueobject.Money;

import java.util.UUID;

/**
 * Projeção do pedido trazida pela ACL (a partir de {@code order.application.OrderResponse}): o
 * identificador, o total e o status. Record do domínio, framework-free — o {@code promotion} fala a
 * própria linguagem na fronteira (PROMO-INTEG-001).
 */
public record OrderView(UUID orderId, Money total, String status) {
}
