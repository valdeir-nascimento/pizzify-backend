package com.pizzify.delivery.presentation.delivery.request;

import com.pizzify.delivery.application.dispatch.DispatchDeliveryCommand;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record DispatchDeliveryRequest(
    @NotNull(message = "O entregador é obrigatório.")
    UUID courierId) {

    public DispatchDeliveryCommand from(final UUID deliveryId) {
        return new DispatchDeliveryCommand(deliveryId, courierId);
    }
}
