package com.pizzify.notification.application.retrieve.list;

import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationEvent;
import com.pizzify.notification.domain.enums.NotificationStatus;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Query;

import java.time.Instant;

public record ListNotificationsQuery(
    int page,
    int size,
    NotificationStatus status,
    NotificationChannel channel,
    NotificationEvent event,
    Instant from,
    Instant to
) implements Query<PageResult<NotificationResponse>> {
}
