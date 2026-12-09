package com.pizzify.delivery.presentation.delivery.request;

import com.pizzify.delivery.application.fail.FailDeliveryCommand;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record FailDeliveryRequest(
    @NotBlank(message = "O motivo da falha é obrigatório.")
    String reason) {

    public FailDeliveryCommand from(final UUID deliveryId) {
        return new FailDeliveryCommand(deliveryId, reason);
    }
}
