package com.pizzify.notification.domain.enums;

/**
 * Evento do ciclo de vida do pedido que o aviso comunica ao cliente. O contexto {@code notification} é
 * consumidor-folha: reage sob demanda a estes eventos (recebidos no comando de envio), sem observar nem
 * alterar os contextos {@code order}/{@code kitchen}/{@code delivery}.
 */
public enum NotificationEvent {
    ORDER_CONFIRMED,
    ORDER_IN_PRODUCTION,
    ORDER_OUT_FOR_DELIVERY,
    ORDER_DELIVERED,
    ORDER_CANCELLED
}
