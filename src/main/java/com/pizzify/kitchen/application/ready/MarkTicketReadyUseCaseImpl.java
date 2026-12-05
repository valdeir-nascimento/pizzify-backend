package com.pizzify.kitchen.application.ready;

import com.pizzify.kitchen.application.common.KitchenRefusals;
import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.kitchen.domain.aggregate.KitchenTicket;
import com.pizzify.kitchen.domain.aggregate.KitchenTicketId;
import com.pizzify.kitchen.domain.event.KitchenTicketReadyEvent;
import com.pizzify.kitchen.domain.gateway.KitchenTicketPersistenceGateway;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MarkTicketReadyUseCaseImpl implements MarkTicketReadyUseCase {

    private final KitchenTicketPersistenceGateway persistence;
    private final ApplicationEventPublisher events;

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
        events.publishEvent(new KitchenTicketReadyEvent(ticket.getOrderId()));
        return Result.success(KitchenTicketResponse.from(ticket));
    }
}
