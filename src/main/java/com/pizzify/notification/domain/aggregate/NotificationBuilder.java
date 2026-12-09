package com.pizzify.notification.domain.aggregate;

import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationEvent;
import com.pizzify.notification.domain.enums.NotificationStatus;
import com.pizzify.notification.domain.valueobject.Recipient;

import java.time.Instant;
import java.util.UUID;

public final class NotificationBuilder {

    private NotificationId id;
    private UUID orderId;
    private UUID customerId;
    private Recipient recipient;
    private NotificationChannel channel;
    private NotificationEvent event;
    private String content;
    private NotificationStatus status;
    private int attemptCount;
    private String lastFailureReason;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant lastAttemptAt;

    NotificationBuilder() {
    }

    public NotificationBuilder id(final NotificationId id) {
        this.id = id;
        return this;
    }

    public NotificationBuilder orderId(final UUID orderId) {
        this.orderId = orderId;
        return this;
    }

    public NotificationBuilder customerId(final UUID customerId) {
        this.customerId = customerId;
        return this;
    }

    public NotificationBuilder recipient(final Recipient recipient) {
        this.recipient = recipient;
        return this;
    }

    public NotificationBuilder channel(final NotificationChannel channel) {
        this.channel = channel;
        return this;
    }

    public NotificationBuilder event(final NotificationEvent event) {
        this.event = event;
        return this;
    }

    public NotificationBuilder content(final String content) {
        this.content = content;
        return this;
    }

    public NotificationBuilder status(final NotificationStatus status) {
        this.status = status;
        return this;
    }

    public NotificationBuilder attemptCount(final int attemptCount) {
        this.attemptCount = attemptCount;
        return this;
    }

    public NotificationBuilder lastFailureReason(final String lastFailureReason) {
        this.lastFailureReason = lastFailureReason;
        return this;
    }

    public NotificationBuilder createdAt(final Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public NotificationBuilder updatedAt(final Instant updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public NotificationBuilder lastAttemptAt(final Instant lastAttemptAt) {
        this.lastAttemptAt = lastAttemptAt;
        return this;
    }

    public Notification build() {
        return new Notification(
            id,
            orderId,
            customerId,
            recipient,
            channel,
            event,
            content,
            status,
            attemptCount,
            lastFailureReason,
            createdAt,
            updatedAt,
            lastAttemptAt
        );
    }
}
