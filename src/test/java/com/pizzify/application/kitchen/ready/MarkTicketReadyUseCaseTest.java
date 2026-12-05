package com.pizzify.application.kitchen.ready;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.kitchen.application.ready.MarkTicketReadyCommand;
import com.pizzify.kitchen.application.ready.MarkTicketReadyUseCaseImpl;
import com.pizzify.kitchen.domain.enums.KitchenErrorCodes;
import com.pizzify.kitchen.domain.enums.ProductionStatus;
import com.pizzify.kitchen.domain.gateway.KitchenTicketPersistenceGateway;
import com.pizzify.kitchen.domain.gateway.OrderProgressionGateway;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static com.pizzify.kitchen.support.KitchenTicketTestDataBuilder.aQueuedTicket;
import static com.pizzify.kitchen.support.KitchenTicketTestDataBuilder.anInProgressTicket;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("MarkTicketReadyUseCase")
class MarkTicketReadyUseCaseTest {

    @Mock
    KitchenTicketPersistenceGateway persistence;

    @Mock
    OrderProgressionGateway orderProgression;

    MarkTicketReadyUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new MarkTicketReadyUseCaseImpl(persistence, orderProgression);
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the ticket does not exist")
    void givenMissingTicket_whenMarkingReady_thenReturnNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<KitchenTicketResponse> result = useCase.execute(new MarkTicketReadyCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        verify(persistence, never()).save(any());
        verify(orderProgression, never()).advanceAfterReady(any());
    }

    @Test
    @DisplayName("Marks READY, persists and then emits the (best-effort) advance signal for the order")
    void givenInProgressTicket_whenMarkingReady_thenReadyAndSignals() {
        UUID orderId = UUID.randomUUID();
        when(persistence.findById(any())).thenReturn(Optional.of(anInProgressTicket().withOrderId(orderId).build()));

        Result<KitchenTicketResponse> result = useCase.execute(new MarkTicketReadyCommand(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(ProductionStatus.READY.name());

        // READY is persisted BEFORE the advance signal: the ticket state is durable regardless of the
        // (best-effort) outcome of the order advance (FR-015). The adapter absorbs any advance failure.
        InOrder inOrder = inOrder(persistence, orderProgression);
        inOrder.verify(persistence).save(any());
        inOrder.verify(orderProgression).advanceAfterReady(eq(orderId));
    }

    @Test
    @DisplayName("Rejects marking ready out of order with CONFLICT")
    void givenQueuedTicket_whenMarkingReady_thenReturnConflict() {
        when(persistence.findById(any())).thenReturn(Optional.of(aQueuedTicket().build()));

        Result<KitchenTicketResponse> result = useCase.execute(new MarkTicketReadyCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(KitchenErrorCodes.KITCHEN_TRANSITION_INVALID.code());
        verify(persistence, never()).save(any());
        verify(orderProgression, never()).advanceAfterReady(any());
    }
}
