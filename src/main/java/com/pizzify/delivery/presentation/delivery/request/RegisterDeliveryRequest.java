package com.pizzify.delivery.presentation.delivery.request;

import com.pizzify.delivery.application.register.RegisterDeliveryCommand;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RegisterDeliveryRequest(
    @NotNull(message = "O pedido é obrigatório.")
    UUID orderId) {

    public RegisterDeliveryCommand from() {
        return new RegisterDeliveryCommand(orderId);
    }
}
