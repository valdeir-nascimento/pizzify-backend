package com.pizzify.notification.domain;

import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationErrorCodes;
import com.pizzify.notification.domain.gateway.CustomerLookupGateway;
import com.pizzify.notification.domain.gateway.OrderLookupGateway;
import com.pizzify.notification.domain.gateway.view.CustomerContact;
import com.pizzify.notification.domain.gateway.view.OrderRef;
import com.pizzify.notification.domain.service.RecipientResolutionService;
import com.pizzify.notification.domain.service.ResolvedRecipient;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RecipientResolutionService")
class RecipientResolutionServiceTest {

    @Mock
    OrderLookupGateway orderLookup;

    @Mock
    CustomerLookupGateway customerLookup;

    RecipientResolutionService service;

    @BeforeEach
    void setUp() {
        service = new RecipientResolutionService(orderLookup, customerLookup);
    }

    @Test
    @DisplayName("Rejects with order.not_found when the order does not exist")
    void givenMissingOrder_whenResolving_thenThrowOrderNotFound() {
        when(orderLookup.find(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.resolve(UUID.randomUUID(), NotificationChannel.EMAIL))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(NotificationErrorCodes.NOTIFICATION_ORDER_NOT_FOUND));
    }

    @Test
    @DisplayName("Rejects with customer.not_found when the customer does not exist")
    void givenMissingCustomer_whenResolving_thenThrowCustomerNotFound() {
        UUID customerId = UUID.randomUUID();
        when(orderLookup.find(any())).thenReturn(Optional.of(new OrderRef(UUID.randomUUID(), customerId)));
        when(customerLookup.find(customerId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.resolve(UUID.randomUUID(), NotificationChannel.EMAIL))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(NotificationErrorCodes.NOTIFICATION_CUSTOMER_NOT_FOUND));
    }

    @Test
    @DisplayName("Rejects with contact.missing when there is no e-mail for EMAIL")
    void givenNoEmail_whenResolvingEmail_thenThrowContactMissing() {
        UUID customerId = UUID.randomUUID();
        when(orderLookup.find(any())).thenReturn(Optional.of(new OrderRef(UUID.randomUUID(), customerId)));
        when(customerLookup.find(customerId)).thenReturn(Optional.of(new CustomerContact("Maria", "  ", "+55 11 98888-7777")));

        assertThatThrownBy(() -> service.resolve(UUID.randomUUID(), NotificationChannel.EMAIL))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(NotificationErrorCodes.NOTIFICATION_CONTACT_MISSING));
    }

    @Test
    @DisplayName("Rejects with contact.missing when there is no phone for SMS")
    void givenNoPhone_whenResolvingSms_thenThrowContactMissing() {
        UUID customerId = UUID.randomUUID();
        when(orderLookup.find(any())).thenReturn(Optional.of(new OrderRef(UUID.randomUUID(), customerId)));
        when(customerLookup.find(customerId)).thenReturn(Optional.of(new CustomerContact("Maria", "maria@pizzify.com", null)));

        assertThatThrownBy(() -> service.resolve(UUID.randomUUID(), NotificationChannel.SMS))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(NotificationErrorCodes.NOTIFICATION_CONTACT_MISSING));
    }

    @Test
    @DisplayName("Resolves the recipient with the e-mail address for EMAIL")
    void givenCustomerWithEmail_whenResolvingEmail_thenRecipientWithEmail() {
        UUID customerId = UUID.randomUUID();
        when(orderLookup.find(any())).thenReturn(Optional.of(new OrderRef(UUID.randomUUID(), customerId)));
        when(customerLookup.find(customerId)).thenReturn(Optional.of(new CustomerContact("Maria", "maria@pizzify.com", "+55 11 98888-7777")));

        ResolvedRecipient resolved = service.resolve(UUID.randomUUID(), NotificationChannel.EMAIL);

        assertThat(resolved.customerId()).isEqualTo(customerId);
        assertThat(resolved.recipient().getName()).isEqualTo("Maria");
        assertThat(resolved.recipient().getChannelAddress()).isEqualTo("maria@pizzify.com");
    }

    @Test
    @DisplayName("Resolves the recipient with the phone address for SMS")
    void givenCustomerWithPhone_whenResolvingSms_thenRecipientWithPhone() {
        UUID customerId = UUID.randomUUID();
        when(orderLookup.find(any())).thenReturn(Optional.of(new OrderRef(UUID.randomUUID(), customerId)));
        when(customerLookup.find(customerId)).thenReturn(Optional.of(new CustomerContact("Maria", "maria@pizzify.com", "+55 11 98888-7777")));

        ResolvedRecipient resolved = service.resolve(UUID.randomUUID(), NotificationChannel.SMS);

        assertThat(resolved.recipient().getChannelAddress()).isEqualTo("+55 11 98888-7777");
    }
}
