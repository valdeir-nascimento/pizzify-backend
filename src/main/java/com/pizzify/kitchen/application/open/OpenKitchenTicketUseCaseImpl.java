package com.pizzify.kitchen.application.open;

import com.pizzify.kitchen.application.common.KitchenRefusals;
import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.kitchen.domain.aggregate.KitchenTicket;
import com.pizzify.kitchen.domain.gateway.KitchenTicketPersistenceGateway;
import com.pizzify.kitchen.domain.service.OrderLookupService;
import com.pizzify.kitchen.domain.service.ResolvedOrder;
import com.pizzify.kitchen.domain.service.TicketUniquenessService;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Abre a comanda de um pedido em preparo. Verifica a unicidade (uma comanda por pedido) e resolve o
 * pedido (existe e em preparo) sobre a ACL, sem {@code try/catch} de fluxo: as recusas do domínio são
 * absorvidas pelo {@link Notification} e traduzidas por {@link KitchenRefusals}. A unicidade é checada
 * primeiro e isolada, para que {@code kitchen.ticket.already_exists} (CONFLICT 409) não se misture às
 * recusas de validação do pedido (422).
 */
@Service
@RequiredArgsConstructor
public class OpenKitchenTicketUseCaseImpl implements OpenKitchenTicketUseCase {

    private final KitchenTicketPersistenceGateway persistence;
    private final OrderLookupService orderLookup;
    private final TicketUniquenessService uniqueness;

    @Override
    @Transactional
    public Result<KitchenTicketResponse> execute(final OpenKitchenTicketCommand command) {
        final UUID orderId = command.orderId();
        final Notification notification = Notification.create();

        notification.validate(() -> {
            uniqueness.requireNoTicketFor(orderId);
            return orderId;
        });
        if (notification.hasErrors()) {
            return Result.failure(KitchenRefusals.from(notification));
        }

        final ResolvedOrder resolved = notification.validate(() -> orderLookup.resolvePreparing(orderId));
        if (notification.hasErrors()) {
            return Result.failure(KitchenRefusals.from(notification));
        }

        final KitchenTicket ticket = notification.validate(() -> KitchenTicket.open(orderId, resolved.items()));
        if (notification.hasErrors()) {
            return Result.failure(KitchenRefusals.from(notification));
        }

        persistence.save(ticket);
        return Result.success(KitchenTicketResponse.from(ticket));
    }
}
