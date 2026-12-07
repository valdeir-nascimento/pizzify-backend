package com.pizzify.application.notification.retry;

import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.notification.application.retry.RetryNotificationCommand;
import com.pizzify.notification.application.retry.RetryNotificationUseCaseImpl;
import com.pizzify.notification.domain.enums.NotificationErrorCodes;
import com.pizzify.notification.domain.enums.NotificationStatus;
import com.pizzify.notification.domain.gateway.NotificationPersistenceGateway;
import com.pizzify.notification.domain.gateway.NotificationSenderGateway;
import com.pizzify.notification.domain.gateway.view.DispatchResult;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static com.pizzify.notification.support.NotificationTestDataBuilder.aFailedNotification;
import static com.pizzify.notification.support.NotificationTestDataBuilder.aSentNotification;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RetryNotificationUseCase")
class RetryNotificationUseCaseTest {

    @Mock
    NotificationPersistenceGateway persistence;

    @Mock
    NotificationSenderGateway sender;

    RetryNotificationUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new RetryNotificationUseCaseImpl(persistence, sender);
    }

    @Test
    @DisplayName("Retries a FAILED notification with sender delivering -> SENT, incrementing attempts")
    void givenFailedAndSenderDelivers_whenRetrying_thenSent() {
        when(persistence.findById(any())).thenReturn(Optional.of(aFailedNotification().build()));
        when(sender.dispatch(any())).thenReturn(DispatchResult.sent());

        Result<NotificationResponse> result = useCase.execute(new RetryNotificationCommand(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(NotificationStatus.SENT.name());
        assertThat(result.value().attemptCount()).isEqualTo(2);
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Retries a FAILED notification with sender failing -> FAILED, updating reason and attempts")
    void givenFailedAndSenderFails_whenRetrying_thenFailed() {
        when(persistence.findById(any())).thenReturn(Optional.of(aFailedNotification().build()));
        when(sender.dispatch(any())).thenReturn(DispatchResult.failed("Ainda indisponível"));

        Result<NotificationResponse> result = useCase.execute(new RetryNotificationCommand(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(NotificationStatus.FAILED.name());
        assertThat(result.value().lastFailureReason()).isEqualTo("Ainda indisponível");
        assertThat(result.value().attemptCount()).isEqualTo(2);
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Rejects retrying a SENT notification with CONFLICT (already_sent)")
    void givenSent_whenRetrying_thenConflict() {
        when(persistence.findById(any())).thenReturn(Optional.of(aSentNotification().build()));

        Result<NotificationResponse> result = useCase.execute(new RetryNotificationCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(NotificationErrorCodes.NOTIFICATION_ALREADY_SENT.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the notification does not exist")
    void givenMissing_whenRetrying_thenNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<NotificationResponse> result = useCase.execute(new RetryNotificationCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(NotificationErrorCodes.NOTIFICATION_NOT_FOUND.code());
        verify(persistence, never()).save(any());
    }
}
