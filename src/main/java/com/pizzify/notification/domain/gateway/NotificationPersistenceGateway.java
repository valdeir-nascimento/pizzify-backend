package com.pizzify.notification.domain.gateway;

import com.pizzify.notification.domain.aggregate.Notification;
import com.pizzify.notification.domain.aggregate.NotificationId;
import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationEvent;

import java.util.Optional;
import java.util.UUID;

public interface NotificationPersistenceGateway {

    Notification save(Notification notification);

    Optional<Notification> findById(NotificationId id);

    boolean existsForOrderEventChannel(UUID orderId, NotificationEvent event, NotificationChannel channel);
}
