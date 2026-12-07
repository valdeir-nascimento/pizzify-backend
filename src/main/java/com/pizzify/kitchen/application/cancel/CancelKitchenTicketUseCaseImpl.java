package com.pizzify.kitchen.application.cancel;

import com.pizzify.kitchen.application.common.KitchenRefusals;
import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.kitchen.domain.aggregate.KitchenTicket;
import com.pizzify.kitchen.domain.aggregate.KitchenTicketId;
import com.pizzify.kitchen.domain.gateway.KitchenTicketPersistenceGateway;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CancelKitchenTicketUseCaseImpl implements CancelKitchenTicketUseCase {

    private final KitchenTicketPersistenceGateway persistence;

    @Override
    @Transactional
    public Result<KitchenTicketResponse> execute(final CancelKitchenTicketCommand command) {
        return persistence.findById(KitchenTicketId.of(command.id()))
            .map(this::cancel)
            .orElseGet(() -> Result.failure(KitchenRefusals.ticketNotFound()));
    }

    private Result<KitchenTicketResponse> cancel(final KitchenTicket ticket) {
        final Notification notification = Notification.create();
        notification.validate(() -> {
            ticket.cancel();
            return ticket;
        });
        if (notification.hasErrors()) {
            return Result.failure(KitchenRefusals.from(notification));
        }
        persistence.save(ticket);
        return Result.success(KitchenTicketResponse.from(ticket));
    }
}
