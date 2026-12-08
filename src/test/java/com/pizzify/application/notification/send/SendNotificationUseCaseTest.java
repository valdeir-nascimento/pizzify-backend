package com.pizzify.application.notification.send;

import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.notification.application.send.SendNotificationCommand;
import com.pizzify.notification.application.send.SendNotificationUseCaseImpl;
import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationErrorCodes;
import com.pizzify.notification.domain.enums.NotificationEvent;
import com.pizzify.notification.domain.enums.NotificationStatus;
import com.pizzify.notification.domain.gateway.CustomerLookupGateway;
import com.pizzify.notification.domain.gateway.NotificationPersistenceGateway;
import com.pizzify.notification.domain.gateway.NotificationSenderGateway;
import com.pizzify.notification.domain.gateway.OrderLookupGateway;
import com.pizzify.notification.domain.gateway.view.CustomerContact;
import com.pizzify.notification.domain.gateway.view.DispatchResult;
import com.pizzify.notification.domain.gateway.view.OrderRef;
import com.pizzify.notification.domain.service.NotificationMessageFactory;
import com.pizzify.notification.domain.service.NotificationUniquenessService;
import com.pizzify.notification.domain.service.RecipientResolutionService;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("SendNotificationUseCase")
class SendNotificationUseCaseTest {

    @Mock
    NotificationPersistenceGateway persistence;

    @Mock
    OrderLookupGateway orderLookup;

    @Mock
    CustomerLookupGateway customerLookup;

    @Mock
    NotificationSenderGateway sender;

    SendNotificationUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new SendNotificationUseCaseImpl(
            persistence,
            new NotificationUniquenessService(persistence),
            new RecipientResolutionService(orderLookup, customerLookup),
            new NotificationMessageFactory(),
            sender);
    }

    private SendNotificationCommand command() {
        return new SendNotificationCommand(UUID.randomUUID(), NotificationEvent.ORDER_CONFIRMED, NotificationChannel.EMAIL);
    }

    private void stubResolvable(final UUID customerId) {
        when(persistence.existsForOrderEventChannel(any(), any(), any())).thenReturn(false);
        when(orderLookup.find(any())).thenReturn(Optional.of(new OrderRef(UUID.randomUUID(), customerId)));
        when(customerLookup.find(customerId))
            .thenReturn(Optional.of(new CustomerContact("Maria", "maria@pizzify.com", "+55 11 98888-7777")));
    }

    @Test
    @DisplayName("Sends successfully -> SENT with attemptCount 1")
    void givenSenderDelivers_whenSending_thenSent() {
        UUID customerId = UUID.randomUUID();
        stubResolvable(customerId);
        when(sender.dispatch(any())).thenReturn(DispatchResult.sent());

        Result<NotificationResponse> result = useCase.execute(command());

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(NotificationStatus.SENT.name());
        assertThat(result.value().attemptCount()).isEqualTo(1);
        assertThat(result.value().recipientAddress()).isEqualTo("maria@pizzify.com");
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Send failure is data: persists FAILED and returns success")
    void givenSenderFails_whenSending_thenFailedButSuccessResult() {
        UUID customerId = UUID.randomUUID();
        stubResolvable(customerId);
        when(sender.dispatch(any())).thenReturn(DispatchResult.failed("Provedor indisponível"));

        Result<NotificationResponse> result = useCase.execute(command());

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(NotificationStatus.FAILED.name());
        assertThat(result.value().lastFailureReason()).isEqualTo("Provedor indisponível");
        assertThat(result.value().attemptCount()).isEqualTo(1);
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Rejects with order.not_found (NOT_FOUND) when the order does not exist")
    void givenMissingOrder_whenSending_thenNotFound() {
        when(persistence.existsForOrderEventChannel(any(), any(), any())).thenReturn(false);
        when(orderLookup.find(any())).thenReturn(Optional.empty());

        Result<NotificationResponse> result = useCase.execute(command());

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(NotificationErrorCodes.NOTIFICATION_ORDER_NOT_FOUND.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects with customer.not_found (NOT_FOUND) when the customer does not exist")
    void givenMissingCustomer_whenSending_thenNotFound() {
        UUID customerId = UUID.randomUUID();
        when(persistence.existsForOrderEventChannel(any(), any(), any())).thenReturn(false);
        when(orderLookup.find(any())).thenReturn(Optional.of(new OrderRef(UUID.randomUUID(), customerId)));
        when(customerLookup.find(customerId)).thenReturn(Optional.empty());

        Result<NotificationResponse> result = useCase.execute(command());

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(NotificationErrorCodes.NOTIFICATION_CUSTOMER_NOT_FOUND.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects with contact.missing (VALIDATION) when the channel contact is absent")
    void givenNoChannelContact_whenSending_thenValidation() {
        UUID customerId = UUID.randomUUID();
        when(persistence.existsForOrderEventChannel(any(), any(), any())).thenReturn(false);
        when(orderLookup.find(any())).thenReturn(Optional.of(new OrderRef(UUID.randomUUID(), customerId)));
        when(customerLookup.find(customerId)).thenReturn(Optional.of(new CustomerContact("Maria", "", "+55 11 98888-7777")));

        Result<NotificationResponse> result = useCase.execute(command());

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("channel");
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects with notification.duplicate (CONFLICT) when the combination already exists")
    void givenDuplicate_whenSending_thenConflict() {
        when(persistence.existsForOrderEventChannel(any(), any(), any())).thenReturn(true);

        Result<NotificationResponse> result = useCase.execute(command());

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(NotificationErrorCodes.NOTIFICATION_DUPLICATE.code());
        verify(persistence, never()).save(any());
    }
}
