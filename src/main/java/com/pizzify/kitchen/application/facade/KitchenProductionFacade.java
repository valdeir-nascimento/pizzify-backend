package com.pizzify.kitchen.application.facade;

import com.pizzify.kitchen.application.cancel.CancelKitchenTicketCommand;
import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.kitchen.application.open.OpenKitchenTicketCommand;
import com.pizzify.kitchen.application.ready.MarkTicketReadyCommand;
import com.pizzify.kitchen.application.start.StartPreparationCommand;
import com.pizzify.shared.application.Result;

public interface KitchenProductionFacade {

    Result<KitchenTicketResponse> open(OpenKitchenTicketCommand command);

    Result<KitchenTicketResponse> start(StartPreparationCommand command);

    Result<KitchenTicketResponse> ready(MarkTicketReadyCommand command);

    Result<KitchenTicketResponse> cancel(CancelKitchenTicketCommand command);
}
