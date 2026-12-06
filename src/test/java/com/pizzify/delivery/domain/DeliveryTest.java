package com.pizzify.delivery.domain;

import com.pizzify.delivery.domain.aggregate.Delivery;
import com.pizzify.delivery.domain.enums.DeliveryErrorCodes;
import com.pizzify.delivery.domain.enums.DeliveryStatus;
import com.pizzify.delivery.domain.valueobject.CustomerContactSnapshot;
import com.pizzify.delivery.domain.valueobject.DeliveryAddressSnapshot;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static com.pizzify.delivery.support.DeliveryTestDataBuilder.aDeliveredDelivery;
import static com.pizzify.delivery.support.DeliveryTestDataBuilder.aFailedDelivery;
import static com.pizzify.delivery.support.DeliveryTestDataBuilder.anAwaitingDispatchDelivery;
import static com.pizzify.delivery.support.DeliveryTestDataBuilder.anEnRouteDelivery;
import static com.pizzify.delivery.support.DeliveryTestDataBuilder.defaultAddress;
import static com.pizzify.delivery.support.DeliveryTestDataBuilder.defaultContact;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Delivery aggregate")
class DeliveryTest {

    private static Delivery register() {
        return Delivery.register(UUID.randomUUID(), defaultAddress(), defaultContact());
    }

    @Test
    @DisplayName("Registers a delivery born AWAITING_DISPATCH with the snapshot and openedAt stamped")
    void givenOrderSnapshot_whenRegistering_thenAwaitingDispatch() {
        UUID orderId = UUID.randomUUID();

        Delivery delivery = Delivery.register(orderId, defaultAddress(), defaultContact());

        assertThat(delivery.getStatus()).isEqualTo(DeliveryStatus.AWAITING_DISPATCH);
        assertThat(delivery.getOrderId()).isEqualTo(orderId);
        assertThat(delivery.getCourierId()).isNull();
        assertThat(delivery.getOpenedAt()).isNotNull();
        assertThat(delivery.getDispatchedAt()).isNull();
        assertThat(delivery.getDeliveredAt()).isNull();
        assertThat(delivery.getFailedAt()).isNull();
        assertThat(delivery.getAddress().street()).isEqualTo("Rua das Flores");
        assertThat(delivery.getContact().name()).isEqualTo("Cliente Padrão");
    }

    @Test
    @DisplayName("Rejects registering without an address snapshot")
    void givenNoAddress_whenRegistering_thenThrowAddressRequired() {
        assertThatThrownBy(() -> Delivery.register(UUID.randomUUID(), null, defaultContact()))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(DeliveryErrorCodes.DELIVERY_ADDRESS_REQUIRED));
    }

    @Test
    @DisplayName("Rejects registering without a contact snapshot")
    void givenNoContact_whenRegistering_thenThrowContactRequired() {
        assertThatThrownBy(() -> Delivery.register(UUID.randomUUID(), defaultAddress(), null))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(DeliveryErrorCodes.DELIVERY_CONTACT_REQUIRED));
    }

    @Test
    @DisplayName("Dispatches AWAITING_DISPATCH -> EN_ROUTE binding the courier and stamping dispatchedAt")
    void givenAwaitingDelivery_whenDispatching_thenEnRoute() {
        Delivery delivery = register();
        UUID courierId = UUID.randomUUID();

        delivery.dispatch(courierId);

        assertThat(delivery.getStatus()).isEqualTo(DeliveryStatus.EN_ROUTE);
        assertThat(delivery.getCourierId()).isEqualTo(courierId);
        assertThat(delivery.getDispatchedAt()).isNotNull();
    }

    @Test
    @DisplayName("Confirms EN_ROUTE -> DELIVERED stamping deliveredAt")
    void givenEnRouteDelivery_whenConfirming_thenDelivered() {
        Delivery delivery = anEnRouteDelivery().build();

        delivery.confirmDelivery();

        assertThat(delivery.getStatus()).isEqualTo(DeliveryStatus.DELIVERED);
        assertThat(delivery.getDeliveredAt()).isNotNull();
    }

    @Test
    @DisplayName("Fails EN_ROUTE -> FAILED stamping failedAt and reason")
    void givenEnRouteDelivery_whenFailing_thenFailedWithReason() {
        Delivery delivery = anEnRouteDelivery().build();

        delivery.fail("Cliente ausente");

        assertThat(delivery.getStatus()).isEqualTo(DeliveryStatus.FAILED);
        assertThat(delivery.getFailedAt()).isNotNull();
        assertThat(delivery.getFailureReason()).isEqualTo("Cliente ausente");
    }

    @Test
    @DisplayName("Redispatches FAILED -> EN_ROUTE clearing the failure reason")
    void givenFailedDelivery_whenDispatching_thenEnRouteAndReasonCleared() {
        Delivery delivery = aFailedDelivery().build();
        UUID courierId = UUID.randomUUID();

        delivery.dispatch(courierId);

        assertThat(delivery.getStatus()).isEqualTo(DeliveryStatus.EN_ROUTE);
        assertThat(delivery.getCourierId()).isEqualTo(courierId);
        assertThat(delivery.getFailureReason()).isNull();
    }

    @Test
    @DisplayName("Rejects failing without a reason")
    void givenEnRouteDelivery_whenFailingWithoutReason_thenThrowReasonRequired() {
        Delivery delivery = anEnRouteDelivery().build();

        assertThatThrownBy(() -> delivery.fail("  "))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(DeliveryErrorCodes.DELIVERY_FAIL_REASON_REQUIRED));
    }

    @Test
    @DisplayName("Rejects confirming a delivery that is not EN_ROUTE (out of order)")
    void givenAwaitingDelivery_whenConfirming_thenThrowTransitionInvalid() {
        Delivery delivery = anAwaitingDispatchDelivery().build();

        assertThatThrownBy(delivery::confirmDelivery)
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(DeliveryErrorCodes.DELIVERY_TRANSITION_INVALID));
    }

    @Test
    @DisplayName("Rejects failing a delivery that is not EN_ROUTE")
    void givenAwaitingDelivery_whenFailing_thenThrowTransitionInvalid() {
        Delivery delivery = anAwaitingDispatchDelivery().build();

        assertThatThrownBy(() -> delivery.fail("Cliente ausente"))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(DeliveryErrorCodes.DELIVERY_TRANSITION_INVALID));
    }

    @Test
    @DisplayName("Rejects dispatching an EN_ROUTE delivery (already dispatched)")
    void givenEnRouteDelivery_whenDispatching_thenThrowTransitionInvalid() {
        Delivery delivery = anEnRouteDelivery().build();

        assertThatThrownBy(() -> delivery.dispatch(UUID.randomUUID()))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(DeliveryErrorCodes.DELIVERY_TRANSITION_INVALID));
    }

    @Test
    @DisplayName("Rejects any transition from the terminal DELIVERED state")
    void givenDeliveredDelivery_whenDispatchingOrConfirmingOrFailing_thenThrowTransitionInvalid() {
        assertThatThrownBy(() -> aDeliveredDelivery().build().dispatch(UUID.randomUUID()))
            .isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> aDeliveredDelivery().build().confirmDelivery())
            .isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> aDeliveredDelivery().build().fail("qualquer"))
            .isInstanceOf(DomainException.class);
    }

    @Test
    @DisplayName("DELIVERED is the only terminal status")
    void deliveredIsTheOnlyTerminalStatus() {
        assertThat(DeliveryStatus.DELIVERED.isTerminal()).isTrue();
        assertThat(DeliveryStatus.AWAITING_DISPATCH.isTerminal()).isFalse();
        assertThat(DeliveryStatus.EN_ROUTE.isTerminal()).isFalse();
        assertThat(DeliveryStatus.FAILED.isTerminal()).isFalse();
    }

    @Test
    @DisplayName("Snapshot value objects compare by value")
    void snapshotsAreValueObjects() {
        DeliveryAddressSnapshot a1 = defaultAddress();
        DeliveryAddressSnapshot a2 = defaultAddress();
        CustomerContactSnapshot c1 = defaultContact();
        CustomerContactSnapshot c2 = defaultContact();

        assertThat(a1).isEqualTo(a2).hasSameHashCodeAs(a2);
        assertThat(c1).isEqualTo(c2).hasSameHashCodeAs(c2);
    }
}
