package com.pizzify.notification.support;

import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.notification.domain.aggregate.Notification;
import com.pizzify.notification.domain.aggregate.NotificationId;
import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationEvent;
import com.pizzify.notification.domain.enums.NotificationStatus;
import com.pizzify.notification.domain.valueobject.Recipient;

import java.time.Instant;
import java.util.UUID;

/**
 * Test Data Builder do agregado {@link Notification}: monta um aviso já existente (reconstituído) com um
 * snapshot válido e marcos/tentativas coerentes com o {@code status} escolhido, sobrescritos de forma
 * fluente só onde o teste se importa (ex.: {@code aFailedNotification().build()}).
 */
public final class NotificationTestDataBuilder {

    private NotificationId id = NotificationId.newId();
    private UUID orderId = UUID.randomUUID();
    private UUID customerId = UUID.randomUUID();
    private Recipient recipient = Recipient.of("Cliente Teste", "cliente@pizzify.com");
    private NotificationChannel channel = NotificationChannel.EMAIL;
    private NotificationEvent event = NotificationEvent.ORDER_CONFIRMED;
    private String content = "Seu pedido foi confirmado.";
    private NotificationStatus status = NotificationStatus.PENDING;
    private int attemptCount = 0;
    private String lastFailureReason = null;
    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();
    private Instant lastAttemptAt = null;

    private NotificationTestDataBuilder() {
    }

    public static NotificationTestDataBuilder aPendingNotification() {
        return new NotificationTestDataBuilder();
    }

    public static NotificationTestDataBuilder aSentNotification() {
        return new NotificationTestDataBuilder().withStatus(NotificationStatus.SENT);
    }

    public static NotificationTestDataBuilder aFailedNotification() {
        return new NotificationTestDataBuilder().withStatus(NotificationStatus.FAILED);
    }

    public NotificationTestDataBuilder withId(final NotificationId id) {
        this.id = id;
        return this;
    }

    public NotificationTestDataBuilder withOrderId(final UUID orderId) {
        this.orderId = orderId;
        return this;
    }

    public NotificationTestDataBuilder withCustomerId(final UUID customerId) {
        this.customerId = customerId;
        return this;
    }

    public NotificationTestDataBuilder withRecipient(final Recipient recipient) {
        this.recipient = recipient;
        return this;
    }

    public NotificationTestDataBuilder withChannel(final NotificationChannel channel) {
        this.channel = channel;
        return this;
    }

    public NotificationTestDataBuilder withEvent(final NotificationEvent event) {
        this.event = event;
        return this;
    }

    public NotificationTestDataBuilder withContent(final String content) {
        this.content = content;
        return this;
    }

    public NotificationTestDataBuilder withStatus(final NotificationStatus status) {
        this.status = status;
        final Instant now = Instant.now();
        switch (status) {
            case PENDING -> {
                this.attemptCount = 0;
                this.lastAttemptAt = null;
                this.lastFailureReason = null;
            }
            case SENT -> {
                this.attemptCount = 1;
                this.lastAttemptAt = now;
                this.lastFailureReason = null;
            }
            case FAILED -> {
                this.attemptCount = 1;
                this.lastAttemptAt = now;
                this.lastFailureReason = this.lastFailureReason == null
                    ? "Provedor de mensageria indisponível" : this.lastFailureReason;
            }
        }
        return this;
    }

    public Notification build() {
        return Notification.builder()
            .id(id)
            .orderId(orderId)
            .customerId(customerId)
            .recipient(recipient)
            .channel(channel)
            .event(event)
            .content(content)
            .status(status)
            .attemptCount(attemptCount)
            .lastFailureReason(lastFailureReason)
            .createdAt(createdAt)
            .updatedAt(updatedAt)
            .lastAttemptAt(lastAttemptAt)
            .build();
    }

    public NotificationResponse buildResponse() {
        return NotificationResponse.from(build());
    }
}
