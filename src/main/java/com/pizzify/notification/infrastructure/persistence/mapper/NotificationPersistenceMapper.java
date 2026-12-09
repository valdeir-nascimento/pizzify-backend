package com.pizzify.notification.infrastructure.persistence.mapper;

import com.pizzify.notification.domain.aggregate.Notification;
import com.pizzify.notification.domain.aggregate.NotificationId;
import com.pizzify.notification.domain.valueobject.Recipient;
import com.pizzify.notification.infrastructure.persistence.entity.NotificationJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class NotificationPersistenceMapper {

    public Notification toDomain(final NotificationJpaEntity entity) {
        return Notification.builder()
            .id(NotificationId.of(entity.getId()))
            .orderId(entity.getOrderId())
            .customerId(entity.getCustomerId())
            .recipient(Recipient.of(entity.getRecipientName(), entity.getRecipientAddress()))
            .channel(entity.getChannel())
            .event(entity.getEvent())
            .content(entity.getContent())
            .status(entity.getStatus())
            .attemptCount(entity.getAttemptCount())
            .lastFailureReason(entity.getLastFailureReason())
            .createdAt(entity.getCreatedAt())
            .updatedAt(entity.getUpdatedAt())
            .lastAttemptAt(entity.getLastAttemptAt())
            .build();
    }

    public NotificationJpaEntity from(final Notification notification) {
        final NotificationJpaEntity entity = new NotificationJpaEntity();
        apply(notification, entity);
        return entity;
    }

    public void apply(final Notification notification, final NotificationJpaEntity entity) {
        entity.setId(notification.getId().getValue());
        entity.setOrderId(notification.getOrderId());
        entity.setCustomerId(notification.getCustomerId());
        entity.setRecipientName(notification.getRecipient().getName());
        entity.setRecipientAddress(notification.getRecipient().getChannelAddress());
        entity.setChannel(notification.getChannel());
        entity.setEvent(notification.getEvent());
        entity.setContent(notification.getContent());
        entity.setStatus(notification.getStatus());
        entity.setAttemptCount(notification.getAttemptCount());
        entity.setLastFailureReason(notification.getLastFailureReason());
        entity.setCreatedAt(notification.getCreatedAt());
        entity.setUpdatedAt(notification.getUpdatedAt());
        entity.setLastAttemptAt(notification.getLastAttemptAt());
    }
}
