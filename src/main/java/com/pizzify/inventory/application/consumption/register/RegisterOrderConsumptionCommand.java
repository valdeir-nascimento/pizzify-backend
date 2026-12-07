package com.pizzify.inventory.application.consumption.register;

import com.pizzify.inventory.application.common.OrderConsumptionResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record RegisterOrderConsumptionCommand(UUID orderId) implements Command<OrderConsumptionResponse> {
}
