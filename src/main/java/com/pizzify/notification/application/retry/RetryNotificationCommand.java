package com.pizzify.notification.application.retry;

import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record RetryNotificationCommand(UUID id) implements Command<NotificationResponse> {
}
