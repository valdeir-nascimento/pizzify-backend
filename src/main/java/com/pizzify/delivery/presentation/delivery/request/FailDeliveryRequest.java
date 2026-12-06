package com.pizzify.delivery.presentation.delivery.request;

import com.pizzify.delivery.application.fail.FailDeliveryCommand;

import java.util.UUID;

public record FailDeliveryRequest(String reason) {

    public FailDeliveryCommand from(final UUID deliveryId) {
        return new FailDeliveryCommand(deliveryId, reason);
    }
}
