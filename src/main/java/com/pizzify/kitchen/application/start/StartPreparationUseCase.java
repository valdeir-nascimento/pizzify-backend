package com.pizzify.kitchen.application.start;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface StartPreparationUseCase extends CommandUseCase<StartPreparationCommand, KitchenTicketResponse> {
}
