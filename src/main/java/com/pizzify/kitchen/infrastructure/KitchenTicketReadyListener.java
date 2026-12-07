package com.pizzify.kitchen.infrastructure;

import com.pizzify.kitchen.domain.event.KitchenTicketReadyEvent;
import com.pizzify.kitchen.domain.gateway.OrderProgressionGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Consome {@link KitchenTicketReadyEvent} <b>depois</b> do commit da transação que marcou a comanda como
 * {@code READY} e emite o sinal de avanço do pedido pela ACL ({@link OrderProgressionGateway}).
 *
 * <p>Rodar em {@link TransactionPhase#AFTER_COMMIT} isola o avanço: ele executa na sua própria transação
 * (o gateway/adapter é {@code @Transactional}) e qualquer falha — recusa de negócio ou exceção técnica —
 * é absorvida pelo adapter, sem reverter o {@code READY} já persistido (KIT-SIG-001 / FR-015). Depende só
 * de abstrações do próprio contexto ({@code kitchen.domain}): não alcança o {@code order} diretamente.
 */
@Component
@RequiredArgsConstructor
public class KitchenTicketReadyListener {

    private final OrderProgressionGateway orderProgression;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTicketReady(final KitchenTicketReadyEvent event) {
        orderProgression.advanceAfterReady(event.orderId());
    }
}
