package com.pizzify.delivery.presentation.delivery.request;

import com.pizzify.delivery.application.dispatch.DispatchDeliveryCommand;

import java.util.UUID;

public record DispatchDeliveryRequest(UUID courierId) {

    public DispatchDeliveryCommand from(final UUID deliveryId) {
        return new DispatchDeliveryCommand(deliveryId, courierId);
    }
}
