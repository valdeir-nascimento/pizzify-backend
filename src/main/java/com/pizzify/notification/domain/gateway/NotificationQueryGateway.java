package com.pizzify.notification.domain.gateway;

import com.pizzify.notification.domain.aggregate.Notification;
import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationEvent;
import com.pizzify.notification.domain.enums.NotificationStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface NotificationQueryGateway {

    List<Notification> findByOrderId(UUID orderId);

    List<Notification> findAll(
        NotificationStatus status,
        NotificationChannel channel,
        NotificationEvent event,
        Instant from,
        Instant to,
        int page,
        int size
    );

    long count(
        NotificationStatus status,
        NotificationChannel channel,
        NotificationEvent event,
        Instant from,
        Instant to
    );
}
