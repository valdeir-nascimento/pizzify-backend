package com.pizzify.kitchen.application.retrieve.get;

import com.pizzify.kitchen.application.common.KitchenRefusals;
import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.kitchen.domain.aggregate.KitchenTicketId;
import com.pizzify.kitchen.domain.gateway.KitchenTicketPersistenceGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetKitchenTicketByIdUseCaseImpl implements GetKitchenTicketByIdUseCase {

    private final KitchenTicketPersistenceGateway persistence;

    @Override
    @Transactional(readOnly = true)
    public Result<KitchenTicketResponse> execute(final GetKitchenTicketByIdQuery query) {
        return persistence.findById(KitchenTicketId.of(query.id()))
            .map(ticket -> Result.success(KitchenTicketResponse.from(ticket)))
            .orElseGet(() -> Result.failure(KitchenRefusals.ticketNotFound()));
    }
}
