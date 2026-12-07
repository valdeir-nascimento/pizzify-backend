package com.pizzify.kitchen.domain.event;

import java.util.Objects;
import java.util.UUID;

/**
 * Evento de domínio: a comanda ficou {@code READY}. Carrega o id do pedido para que o sinal de avanço
 * (best-effort, KIT-SIG-001) seja emitido pela fronteira <b>após</b> o commit do estado da comanda.
 *
 * <p>Publicar o avanço somente depois do commit garante que o {@code READY} — a verdade do preparo — seja
 * durável mesmo que o avanço do pedido falhe tecnicamente (uma falha no avanço roda numa transação
 * própria e não reverte a comanda). POJO puro: sem dependência de framework.
 */
public record KitchenTicketReadyEvent(UUID orderId) {

    public KitchenTicketReadyEvent {
        Objects.requireNonNull(orderId, "orderId");
    }
}
