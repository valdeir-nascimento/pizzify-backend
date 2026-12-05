package com.pizzify.kitchen.application.start;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record StartPreparationCommand(UUID id) implements Command<KitchenTicketResponse> {
}
