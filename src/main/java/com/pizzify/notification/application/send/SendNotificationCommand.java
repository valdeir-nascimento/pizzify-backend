package com.pizzify.notification.application.send;

import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationEvent;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record SendNotificationCommand(UUID orderId, NotificationEvent event, NotificationChannel channel)
    implements Command<NotificationResponse> {
}
