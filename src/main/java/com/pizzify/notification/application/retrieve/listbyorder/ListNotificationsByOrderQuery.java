package com.pizzify.notification.application.retrieve.listbyorder;

import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.shared.application.Query;

import java.util.List;
import java.util.UUID;

public record ListNotificationsByOrderQuery(UUID orderId) implements Query<List<NotificationResponse>> {
}
