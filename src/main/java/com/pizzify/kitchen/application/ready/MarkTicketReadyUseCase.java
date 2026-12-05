package com.pizzify.kitchen.application.ready;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface MarkTicketReadyUseCase extends CommandUseCase<MarkTicketReadyCommand, KitchenTicketResponse> {
}
