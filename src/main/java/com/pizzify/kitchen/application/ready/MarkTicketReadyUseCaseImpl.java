package com.pizzify.kitchen.application.ready;

import com.pizzify.kitchen.application.common.KitchenRefusals;
import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.kitchen.domain.aggregate.KitchenTicket;
import com.pizzify.kitchen.domain.aggregate.KitchenTicketId;
import com.pizzify.kitchen.domain.gateway.KitchenTicketPersistenceGateway;
import com.pizzify.kitchen.domain.gateway.OrderProgressionGateway;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Marca a comanda como pronta e, em seguida, emite o sinal de avanço do pedido pela ACL (KIT-SIG-001).
 *
 * <p>O avanço é best-effort: {@link OrderProgressionGateway#advanceAfterReady} nunca lança (o adapter
 * loga e absorve qualquer falha, inclusive um {@code Result} de falha devolvido pelo {@code OrderFacade}).
 * Como as recusas de negócio do pedido voltam como valor (não exceção), elas não marcam a transação
 * para rollback, e o estado {@code READY} da comanda — a verdade do preparo — persiste mesmo quando o
 * pedido não pode avançar (FR-015).
 */
@Service
@RequiredArgsConstructor
public class MarkTicketReadyUseCaseImpl implements MarkTicketReadyUseCase {

    private final KitchenTicketPersistenceGateway persistence;
    private final OrderProgressionGateway orderProgression;

    @Override
    @Transactional
    public Result<KitchenTicketResponse> execute(final MarkTicketReadyCommand command) {
        return persistence.findById(KitchenTicketId.of(command.id()))
            .map(this::markReady)
            .orElseGet(() -> Result.failure(KitchenRefusals.ticketNotFound()));
    }

    private Result<KitchenTicketResponse> markReady(final KitchenTicket ticket) {
        final Notification notification = Notification.create();
        notification.validate(() -> {
            ticket.markReady();
            return ticket;
        });
        if (notification.hasErrors()) {
            return Result.failure(KitchenRefusals.from(notification));
        }
        persistence.save(ticket);
        orderProgression.advanceAfterReady(ticket.getOrderId());
        return Result.success(KitchenTicketResponse.from(ticket));
    }
}
