package com.pizzify.inventory.presentation.consumption.request;

import com.pizzify.inventory.application.consumption.register.RegisterOrderConsumptionCommand;

import java.util.UUID;

public record RegisterConsumptionRequest(UUID orderId) {

    public RegisterOrderConsumptionCommand toCommand() {
        return new RegisterOrderConsumptionCommand(orderId);
    }
}
