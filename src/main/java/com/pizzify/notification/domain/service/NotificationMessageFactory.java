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
            case ORDER_CONFIRMED -> "Seu pedido " + orderId + " foi confirmado. Já vamos começar a prepará-lo!";
            case ORDER_IN_PRODUCTION -> "Seu pedido " + orderId + " entrou em produção na cozinha.";
            case ORDER_OUT_FOR_DELIVERY -> "Seu pedido " + orderId + " saiu para entrega e chega logo.";
            case ORDER_DELIVERED -> "Seu pedido " + orderId + " foi entregue. Bom apetite!";
            case ORDER_CANCELLED -> "Seu pedido " + orderId + " foi cancelado.";
        };
    }
}
