package com.pizzify.notification.presentation.notification.request;

import com.pizzify.notification.application.send.SendNotificationCommand;
import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationEvent;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record SendNotificationRequest(
    @NotNull(message = "O pedido é obrigatório.")
    UUID orderId,

    @NotNull(message = "O evento é obrigatório.")
    NotificationEvent event,

    @NotNull(message = "O canal é obrigatório.")
    NotificationChannel channel) {

    public SendNotificationCommand from() {
        return new SendNotificationCommand(orderId, event, channel);
    }
}
