package com.pizzify.application.notification.retrieve.get;

import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.notification.application.retrieve.get.GetNotificationByIdQuery;
import com.pizzify.notification.application.retrieve.get.GetNotificationByIdUseCaseImpl;
import com.pizzify.notification.domain.enums.NotificationErrorCodes;
import com.pizzify.notification.domain.gateway.NotificationPersistenceGateway;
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

import static com.pizzify.notification.support.NotificationTestDataBuilder.aSentNotification;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetNotificationByIdUseCase")
class GetNotificationByIdUseCaseTest {

    @Mock
    NotificationPersistenceGateway persistence;

    GetNotificationByIdUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetNotificationByIdUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("Returns the notification when it exists")
    void givenExisting_whenGetting_thenResponse() {
        when(persistence.findById(any())).thenReturn(Optional.of(aSentNotification().build()));

        Result<NotificationResponse> result = useCase.execute(new GetNotificationByIdQuery(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo("SENT");
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the notification does not exist")
    void givenMissing_whenGetting_thenNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<NotificationResponse> result = useCase.execute(new GetNotificationByIdQuery(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(NotificationErrorCodes.NOTIFICATION_NOT_FOUND.code());
    }
}
