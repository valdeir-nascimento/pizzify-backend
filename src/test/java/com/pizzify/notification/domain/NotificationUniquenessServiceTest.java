package com.pizzify.notification.domain;

import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationErrorCodes;
import com.pizzify.notification.domain.enums.NotificationEvent;
import com.pizzify.notification.domain.gateway.NotificationPersistenceGateway;
import com.pizzify.notification.domain.service.NotificationUniquenessService;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("NotificationUniquenessService")
class NotificationUniquenessServiceTest {

    @Mock
    NotificationPersistenceGateway persistence;

    NotificationUniquenessService service;

    @BeforeEach
    void setUp() {
        service = new NotificationUniquenessService(persistence);
    }

    @Test
    @DisplayName("Rejects a duplicate (order, event, channel) combination")
    void givenExistingNotification_whenRequiring_thenThrowDuplicate() {
        when(persistence.existsForOrderEventChannel(any(), eq(NotificationEvent.ORDER_CONFIRMED), eq(NotificationChannel.EMAIL)))
            .thenReturn(true);

        assertThatThrownBy(() -> service.requireNotNotified(UUID.randomUUID(), NotificationEvent.ORDER_CONFIRMED, NotificationChannel.EMAIL))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(NotificationErrorCodes.NOTIFICATION_DUPLICATE));
    }

    @Test
    @DisplayName("Allows a new combination")
    void givenNoNotification_whenRequiring_thenNoException() {
        when(persistence.existsForOrderEventChannel(any(), any(), any())).thenReturn(false);

        assertThatCode(() -> service.requireNotNotified(UUID.randomUUID(), NotificationEvent.ORDER_DELIVERED, NotificationChannel.SMS))
            .doesNotThrowAnyException();
    }
}
