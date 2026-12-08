package com.pizzify.notification.domain;

import com.pizzify.notification.domain.aggregate.Notification;
import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationErrorCodes;
import com.pizzify.notification.domain.enums.NotificationEvent;
import com.pizzify.notification.domain.enums.NotificationStatus;
import com.pizzify.notification.domain.valueobject.Recipient;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static com.pizzify.notification.support.NotificationTestDataBuilder.aFailedNotification;
import static com.pizzify.notification.support.NotificationTestDataBuilder.aPendingNotification;
import static com.pizzify.notification.support.NotificationTestDataBuilder.aSentNotification;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Notification aggregate")
class NotificationTest {

    private static Notification create() {
        return Notification.create(
            UUID.randomUUID(),
            UUID.randomUUID(),
            Recipient.of("Cliente Teste", "cliente@pizzify.com"),
            NotificationChannel.EMAIL,
            NotificationEvent.ORDER_CONFIRMED,
            "Seu pedido foi confirmado.");
    }

    @Test
    @DisplayName("Creates a notification born PENDING with attemptCount 0 and createdAt stamped")
    void givenValidData_whenCreating_thenPending() {
        Notification notification = create();

        assertThat(notification.getStatus()).isEqualTo(NotificationStatus.PENDING);
        assertThat(notification.getAttemptCount()).isZero();
        assertThat(notification.getCreatedAt()).isNotNull();
        assertThat(notification.getUpdatedAt()).isNotNull();
        assertThat(notification.getLastAttemptAt()).isNull();
        assertThat(notification.getLastFailureReason()).isNull();
        assertThat(notification.getChannel()).isEqualTo(NotificationChannel.EMAIL);
        assertThat(notification.getEvent()).isEqualTo(NotificationEvent.ORDER_CONFIRMED);
        assertThat(notification.getContent()).isEqualTo("Seu pedido foi confirmado.");
        assertThat(notification.getRecipient().getChannelAddress()).isEqualTo("cliente@pizzify.com");
    }

    @Test
    @DisplayName("markSent takes PENDING -> SENT, incrementing attempts and stamping lastAttemptAt")
    void givenPending_whenMarkSent_thenSent() {
        Notification notification = aPendingNotification().build();

        notification.markSent();

        assertThat(notification.getStatus()).isEqualTo(NotificationStatus.SENT);
        assertThat(notification.getAttemptCount()).isEqualTo(1);
        assertThat(notification.getLastAttemptAt()).isNotNull();
    }

    @Test
    @DisplayName("markFailed takes PENDING -> FAILED, recording the reason and incrementing attempts")
    void givenPending_whenMarkFailed_thenFailedWithReason() {
        Notification notification = aPendingNotification().build();

        notification.markFailed("Provedor indisponível");

        assertThat(notification.getStatus()).isEqualTo(NotificationStatus.FAILED);
        assertThat(notification.getLastFailureReason()).isEqualTo("Provedor indisponível");
        assertThat(notification.getAttemptCount()).isEqualTo(1);
        assertThat(notification.getLastAttemptAt()).isNotNull();
    }

    @Test
    @DisplayName("markSent takes FAILED -> SENT on a successful retry")
    void givenFailed_whenMarkSent_thenSent() {
        Notification notification = aFailedNotification().build();

        notification.markSent();

        assertThat(notification.getStatus()).isEqualTo(NotificationStatus.SENT);
        assertThat(notification.getAttemptCount()).isEqualTo(2);
    }

    @Test
    @DisplayName("markFailed keeps FAILED on a new failure, incrementing attempts")
    void givenFailed_whenMarkFailedAgain_thenFailedWithMoreAttempts() {
        Notification notification = aFailedNotification().build();

        notification.markFailed("Nova falha");

        assertThat(notification.getStatus()).isEqualTo(NotificationStatus.FAILED);
        assertThat(notification.getLastFailureReason()).isEqualTo("Nova falha");
        assertThat(notification.getAttemptCount()).isEqualTo(2);
    }

    @Test
    @DisplayName("markSent rejects a SENT notification (already_sent)")
    void givenSent_whenMarkSent_thenThrowAlreadySent() {
        Notification notification = aSentNotification().build();

        assertThatThrownBy(notification::markSent)
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(NotificationErrorCodes.NOTIFICATION_ALREADY_SENT));
    }

    @Test
    @DisplayName("markFailed rejects a SENT notification (already_sent)")
    void givenSent_whenMarkFailed_thenThrowAlreadySent() {
        Notification notification = aSentNotification().build();

        assertThatThrownBy(() -> notification.markFailed("x"))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(NotificationErrorCodes.NOTIFICATION_ALREADY_SENT));
    }

    @Test
    @DisplayName("ensureRetryable rejects a SENT notification and allows FAILED/PENDING")
    void givenSent_whenEnsureRetryable_thenThrowAlreadySent() {
        assertThatThrownBy(() -> aSentNotification().build().ensureRetryable())
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(NotificationErrorCodes.NOTIFICATION_ALREADY_SENT));

        aFailedNotification().build().ensureRetryable();
        aPendingNotification().build().ensureRetryable();
    }

    @Test
    @DisplayName("SENT is the only terminal status")
    void sentIsTheOnlyTerminalStatus() {
        assertThat(NotificationStatus.SENT.isTerminal()).isTrue();
        assertThat(NotificationStatus.PENDING.isTerminal()).isFalse();
        assertThat(NotificationStatus.FAILED.isTerminal()).isFalse();
        assertThat(NotificationStatus.FAILED.isRetryable()).isTrue();
    }
}
