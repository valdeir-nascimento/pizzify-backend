package com.pizzify.kitchen.application.cancel;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface CancelKitchenTicketUseCase extends CommandUseCase<CancelKitchenTicketCommand, KitchenTicketResponse> {
}
