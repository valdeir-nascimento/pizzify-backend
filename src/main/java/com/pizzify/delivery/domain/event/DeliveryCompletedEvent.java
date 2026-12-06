package com.pizzify.delivery.domain.event;

import java.util.Objects;
import java.util.UUID;

/**
 * Evento de domínio: a entrega foi concluída ({@code DELIVERED}). Carrega o id do pedido para que o sinal
 * de avanço seja emitido pela fronteira <b>após</b> o commit do estado da
 * entrega.
 *
 * <p>Publicar o avanço somente depois do commit garante que o {@code DELIVERED} — a verdade da logística —
 * seja durável mesmo que o avanço do pedido falhe tecnicamente (o avanço roda numa transação própria e não
 * reverte a entrega). POJO puro: sem dependência de framework.
 */
public record DeliveryCompletedEvent(UUID orderId) {

    public DeliveryCompletedEvent {
        Objects.requireNonNull(orderId, "orderId");
    }
}
