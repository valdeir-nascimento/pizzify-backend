package com.pizzify.notification.infrastructure.persistence.mapper;

import com.pizzify.notification.domain.aggregate.Notification;
import com.pizzify.notification.domain.aggregate.NotificationId;
import com.pizzify.notification.domain.valueobject.Recipient;
import com.pizzify.notification.infrastructure.persistence.entity.NotificationJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class NotificationPersistenceMapper {

    public Notification toDomain(final NotificationJpaEntity entity) {
        return Notification.reconstitute(
            NotificationId.of(entity.getId()),
            entity.getOrderId(),
            entity.getCustomerId(),
            Recipient.of(entity.getRecipientName(), entity.getRecipientAddress()),
            entity.getChannel(),
            entity.getEvent(),
            entity.getContent(),
            entity.getStatus(),
            entity.getAttemptCount(),
            entity.getLastFailureReason(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getLastAttemptAt()
        );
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
