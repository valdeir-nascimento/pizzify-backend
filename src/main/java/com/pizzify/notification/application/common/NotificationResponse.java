package com.pizzify.notification.application.common;

import com.pizzify.notification.domain.aggregate.Notification;

import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(
    UUID id,
    UUID orderId,
    UUID customerId,
    String recipientName,
    String recipientAddress,
    String channel,
    String event,
    String content,
    String status,
    int attemptCount,
    String lastFailureReason,
    Instant createdAt,
    Instant updatedAt,
    Instant lastAttemptAt
) {

    public static NotificationResponse from(final Notification notification) {
        return new NotificationResponse(
            notification.getId().getValue(),
            notification.getOrderId(),
            notification.getCustomerId(),
            notification.getRecipient().getName(),
            notification.getRecipient().getChannelAddress(),
            notification.getChannel().name(),
            notification.getEvent().name(),
            notification.getContent(),
            notification.getStatus().name(),
            notification.getAttemptCount(),
            notification.getLastFailureReason(),
            notification.getCreatedAt(),
            notification.getUpdatedAt(),
            notification.getLastAttemptAt()
        );
    }
}
