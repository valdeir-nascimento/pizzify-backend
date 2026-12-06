package com.pizzify.delivery.infrastructure;

import com.pizzify.delivery.domain.event.DeliveryCompletedEvent;
import com.pizzify.delivery.domain.gateway.OrderProgressionGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Consome {@link DeliveryCompletedEvent} <b>depois</b> do commit da transação que marcou a entrega como
 * {@code DELIVERED} e emite o sinal de avanço do pedido pela ACL ({@link OrderProgressionGateway}).
 *
 * <p>Rodar em {@link TransactionPhase#AFTER_COMMIT} isola o avanço: ele executa na sua própria transação
 * (o {@code OrderAdvanceTransaction} é {@code REQUIRES_NEW}) e qualquer falha — recusa de negócio ou
 * exceção técnica — é absorvida pelo adapter, sem reverter o {@code DELIVERED} já persistido.
 * Espelha o elo cozinha↔order. Depende só de abstrações do próprio contexto
 * ({@code delivery.domain}): não alcança o {@code order} diretamente.
 */
@Component
@RequiredArgsConstructor
public class DeliveryCompletedListener {

    private final OrderProgressionGateway orderProgression;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onDeliveryCompleted(final DeliveryCompletedEvent event) {
        orderProgression.advanceAfterDelivered(event.orderId());
    }
}
