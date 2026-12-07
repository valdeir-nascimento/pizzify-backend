package com.pizzify.application.kitchen.start;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.kitchen.application.start.StartPreparationCommand;
import com.pizzify.kitchen.application.start.StartPreparationUseCaseImpl;
import com.pizzify.kitchen.domain.enums.KitchenErrorCodes;
import com.pizzify.kitchen.domain.enums.ProductionStatus;
import com.pizzify.kitchen.domain.gateway.KitchenTicketPersistenceGateway;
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

import static com.pizzify.kitchen.support.KitchenTicketTestDataBuilder.aQueuedTicket;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("StartPreparationUseCase")
class StartPreparationUseCaseTest {

    @Mock
    KitchenTicketPersistenceGateway persistence;

    StartPreparationUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new StartPreparationUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the ticket does not exist")
    void givenMissingTicket_whenStarting_thenReturnNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<KitchenTicketResponse> result = useCase.execute(new StartPreparationCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Starts a queued ticket and persists IN_PROGRESS")
    void givenQueuedTicket_whenStarting_thenInProgressAndSaved() {
        when(persistence.findById(any())).thenReturn(Optional.of(aQueuedTicket().build()));

        Result<KitchenTicketResponse> result = useCase.execute(new StartPreparationCommand(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(ProductionStatus.IN_PROGRESS.name());
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Rejects starting a non-queued ticket with CONFLICT")
    void givenReadyTicket_whenStarting_thenReturnConflict() {
        when(persistence.findById(any()))
            .thenReturn(Optional.of(aQueuedTicket().withStatus(ProductionStatus.READY).build()));

        Result<KitchenTicketResponse> result = useCase.execute(new StartPreparationCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(KitchenErrorCodes.KITCHEN_TRANSITION_INVALID.code());
        verify(persistence, never()).save(any());
    }
}
