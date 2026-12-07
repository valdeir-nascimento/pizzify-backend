package com.pizzify.kitchen.application.cancel;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record CancelKitchenTicketCommand(UUID id) implements Command<KitchenTicketResponse> {
}
