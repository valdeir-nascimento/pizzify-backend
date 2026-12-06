package com.pizzify.kitchen.application.facade;

import com.pizzify.kitchen.application.cancel.CancelKitchenTicketCommand;
import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.kitchen.application.retrieve.get.GetKitchenTicketByIdQuery;
import com.pizzify.kitchen.application.retrieve.get.GetKitchenTicketByOrderQuery;
import com.pizzify.kitchen.application.open.OpenKitchenTicketCommand;
import com.pizzify.kitchen.application.retrieve.queue.ListProductionQueueQuery;
import com.pizzify.kitchen.application.ready.MarkTicketReadyCommand;
import com.pizzify.kitchen.application.start.StartPreparationCommand;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;

/**
 * Porta pública do bounded context {@code kitchen} (KIT-INTEG-001): o único ponto por onde outro
 * contexto o alcança, pela sua ACL.
 */
public interface KitchenFacade {

    Result<KitchenTicketResponse> open(OpenKitchenTicketCommand command);

    Result<KitchenTicketResponse> getById(GetKitchenTicketByIdQuery query);

    Result<KitchenTicketResponse> getByOrder(GetKitchenTicketByOrderQuery query);

    Result<PageResult<KitchenTicketResponse>> queue(ListProductionQueueQuery query);

    Result<KitchenTicketResponse> start(StartPreparationCommand command);

    Result<KitchenTicketResponse> ready(MarkTicketReadyCommand command);

    Result<KitchenTicketResponse> cancel(CancelKitchenTicketCommand command);
}
