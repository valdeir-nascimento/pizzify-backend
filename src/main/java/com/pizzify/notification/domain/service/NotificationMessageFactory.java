package com.pizzify.notification.domain.service;

import com.pizzify.notification.domain.enums.NotificationEvent;
import com.pizzify.notification.domain.gateway.view.OrderRef;

/**
 * Monta o conteúdo do aviso a partir do evento do pedido. Texto padronizado e específico por evento,
 * sempre referenciando o pedido. Serviço de domínio sem estado (framework-free).
 */
public class NotificationMessageFactory {

    public String build(final NotificationEvent event, final OrderRef order) {
        final String orderId = order.orderId().toString();
        return switch (event) {
            case ORDER_CONFIRMED -> "Seu pedido %s foi confirmado. Já vamos começar a prepará-lo!".formatted(orderId);
            case ORDER_IN_PRODUCTION -> "Seu pedido %s entrou em produção na cozinha.".formatted(orderId);
            case ORDER_OUT_FOR_DELIVERY -> "Seu pedido %s saiu para entrega e chega logo.".formatted(orderId);
            case ORDER_DELIVERED -> "Seu pedido %s foi entregue. Bom apetite!".formatted(orderId);
            case ORDER_CANCELLED -> "Seu pedido %s foi cancelado.".formatted(orderId);
        };
    }
}
