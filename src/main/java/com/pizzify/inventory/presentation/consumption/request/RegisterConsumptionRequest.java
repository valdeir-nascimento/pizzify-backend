package com.pizzify.inventory.presentation.consumption.request;

import com.pizzify.inventory.application.consumption.register.RegisterOrderConsumptionCommand;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RegisterConsumptionRequest(
    @NotNull(message = "O pedido é obrigatório.")
    UUID orderId) {

    public RegisterOrderConsumptionCommand toCommand() {
        return new RegisterOrderConsumptionCommand(orderId);
    }
}
