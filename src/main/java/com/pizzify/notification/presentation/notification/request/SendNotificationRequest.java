package com.pizzify.notification.presentation.notification.request;

import com.pizzify.notification.application.send.SendNotificationCommand;
import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationEvent;

import java.util.UUID;

public record SendNotificationRequest(UUID orderId, NotificationEvent event, NotificationChannel channel) {

    public SendNotificationCommand from() {
        return new SendNotificationCommand(orderId, event, channel);
    }
}
