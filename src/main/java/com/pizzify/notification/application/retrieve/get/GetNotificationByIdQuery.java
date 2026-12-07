package com.pizzify.notification.application.retrieve.get;

import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.shared.application.Query;

import java.util.UUID;

public record GetNotificationByIdQuery(UUID id) implements Query<NotificationResponse> {
}
