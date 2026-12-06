package com.pizzify.kitchen.application.facade;

import com.pizzify.kitchen.application.cancel.CancelKitchenTicketCommand;
import com.pizzify.kitchen.application.cancel.CancelKitchenTicketUseCase;
import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.kitchen.application.retrieve.get.GetKitchenTicketByIdQuery;
import com.pizzify.kitchen.application.retrieve.get.GetKitchenTicketByIdUseCase;
import com.pizzify.kitchen.application.retrieve.get.GetKitchenTicketByOrderQuery;
import com.pizzify.kitchen.application.retrieve.get.GetKitchenTicketByOrderUseCase;
import com.pizzify.kitchen.application.open.OpenKitchenTicketCommand;
import com.pizzify.kitchen.application.open.OpenKitchenTicketUseCase;
import com.pizzify.kitchen.application.retrieve.queue.ListProductionQueueQuery;
import com.pizzify.kitchen.application.retrieve.queue.ListProductionQueueUseCase;
import com.pizzify.kitchen.application.ready.MarkTicketReadyCommand;
import com.pizzify.kitchen.application.ready.MarkTicketReadyUseCase;
import com.pizzify.kitchen.application.start.StartPreparationCommand;
import com.pizzify.kitchen.application.start.StartPreparationUseCase;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KitchenFacadeApplicationService implements KitchenFacade {

    private final OpenKitchenTicketUseCase openKitchenTicketUseCase;
    private final GetKitchenTicketByIdUseCase getKitchenTicketByIdUseCase;
    private final GetKitchenTicketByOrderUseCase getKitchenTicketByOrderUseCase;
    private final ListProductionQueueUseCase listProductionQueueUseCase;
    private final StartPreparationUseCase startPreparationUseCase;
    private final MarkTicketReadyUseCase markTicketReadyUseCase;
    private final CancelKitchenTicketUseCase cancelKitchenTicketUseCase;

    @Override
    public Result<KitchenTicketResponse> open(final OpenKitchenTicketCommand command) {
        return openKitchenTicketUseCase.execute(command);
    }

    @Override
    public Result<KitchenTicketResponse> getById(final GetKitchenTicketByIdQuery query) {
        return getKitchenTicketByIdUseCase.execute(query);
    }

    @Override
    public Result<KitchenTicketResponse> getByOrder(final GetKitchenTicketByOrderQuery query) {
        return getKitchenTicketByOrderUseCase.execute(query);
    }

    @Override
    public Result<PageResult<KitchenTicketResponse>> queue(final ListProductionQueueQuery query) {
        return listProductionQueueUseCase.execute(query);
    }

    @Override
    public Result<KitchenTicketResponse> start(final StartPreparationCommand command) {
        return startPreparationUseCase.execute(command);
    }

    @Override
    public Result<KitchenTicketResponse> ready(final MarkTicketReadyCommand command) {
        return markTicketReadyUseCase.execute(command);
    }

    @Override
    public Result<KitchenTicketResponse> cancel(final CancelKitchenTicketCommand command) {
        return cancelKitchenTicketUseCase.execute(command);
    }
}
