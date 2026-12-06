package com.pizzify.delivery.presentation.delivery.request;

import com.pizzify.delivery.application.register.RegisterDeliveryCommand;

import java.util.UUID;

public record RegisterDeliveryRequest(UUID orderId) {

    public RegisterDeliveryCommand from() {
        return new RegisterDeliveryCommand(orderId);
    }
}
