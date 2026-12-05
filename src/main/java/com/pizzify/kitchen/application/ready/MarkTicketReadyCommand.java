package com.pizzify.kitchen.application.ready;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record MarkTicketReadyCommand(UUID id) implements Command<KitchenTicketResponse> {
}
