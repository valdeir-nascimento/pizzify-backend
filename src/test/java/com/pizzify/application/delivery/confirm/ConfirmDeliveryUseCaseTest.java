package com.pizzify.application.delivery.confirm;

import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.delivery.application.confirm.ConfirmDeliveryCommand;
import com.pizzify.delivery.application.confirm.ConfirmDeliveryUseCaseImpl;
import com.pizzify.delivery.domain.enums.DeliveryErrorCodes;
import com.pizzify.delivery.domain.enums.DeliveryStatus;
import com.pizzify.delivery.domain.event.DeliveryCompletedEvent;
import com.pizzify.delivery.domain.gateway.DeliveryPersistenceGateway;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;
import java.util.UUID;

import static com.pizzify.delivery.support.DeliveryTestDataBuilder.anAwaitingDispatchDelivery;
import static com.pizzify.delivery.support.DeliveryTestDataBuilder.anEnRouteDelivery;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ConfirmDeliveryUseCase")
class ConfirmDeliveryUseCaseTest {

    @Mock
    DeliveryPersistenceGateway persistence;

    @Mock
    ApplicationEventPublisher events;

    ConfirmDeliveryUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new ConfirmDeliveryUseCaseImpl(persistence, events);
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the delivery does not exist")
    void givenMissingDelivery_whenConfirming_thenReturnNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<DeliveryResponse> result = useCase.execute(new ConfirmDeliveryCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        verify(persistence, never()).save(any());
        verify(events, never()).publishEvent(any());
    }

    @Test
    @DisplayName("Confirms DELIVERED, persists and then publishes the (best-effort) advance event")
    void givenEnRouteDelivery_whenConfirming_thenDeliveredAndPublishesEvent() {
        UUID orderId = UUID.randomUUID();
        when(persistence.findById(any())).thenReturn(Optional.of(anEnRouteDelivery().withOrderId(orderId).build()));

        Result<DeliveryResponse> result = useCase.execute(new ConfirmDeliveryCommand(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(DeliveryStatus.DELIVERED.name());

        // DELIVERED is persisted BEFORE the advance event is published; the event is consumed only AFTER
        // commit (DeliveryCompletedListener), so the delivery state is durable regardless of the
        // (best-effort) outcome of the order advance (DEL-SIG-001 / FR-019, FR-020).
        InOrder inOrder = inOrder(persistence, events);
        inOrder.verify(persistence).save(any());
        inOrder.verify(events).publishEvent(new DeliveryCompletedEvent(orderId));
    }

    @Test
    @DisplayName("Rejects confirming out of order with CONFLICT")
    void givenAwaitingDelivery_whenConfirming_thenReturnConflict() {
        when(persistence.findById(any())).thenReturn(Optional.of(anAwaitingDispatchDelivery().build()));

        Result<DeliveryResponse> result = useCase.execute(new ConfirmDeliveryCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(DeliveryErrorCodes.DELIVERY_TRANSITION_INVALID.code());
        verify(persistence, never()).save(any());
        verify(events, never()).publishEvent(any());
    }
}
