package com.pizzify.kitchen.application.open;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record OpenKitchenTicketCommand(UUID orderId) implements Command<KitchenTicketResponse> {
}
