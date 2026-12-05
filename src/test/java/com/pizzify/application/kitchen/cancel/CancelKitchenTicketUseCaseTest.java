package com.pizzify.application.kitchen.cancel;

import com.pizzify.kitchen.application.cancel.CancelKitchenTicketCommand;
import com.pizzify.kitchen.application.cancel.CancelKitchenTicketUseCaseImpl;
import com.pizzify.kitchen.application.common.KitchenTicketResponse;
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
@DisplayName("CancelKitchenTicketUseCase")
class CancelKitchenTicketUseCaseTest {

    @Mock
    KitchenTicketPersistenceGateway persistence;

    CancelKitchenTicketUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new CancelKitchenTicketUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the ticket does not exist")
    void givenMissingTicket_whenCancelling_thenReturnNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<KitchenTicketResponse> result = useCase.execute(new CancelKitchenTicketCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Cancels a QUEUED ticket and persists CANCELLED")
    void givenQueuedTicket_whenCancelling_thenCancelledAndSaved() {
        when(persistence.findById(any())).thenReturn(Optional.of(aQueuedTicket().build()));

        Result<KitchenTicketResponse> result = useCase.execute(new CancelKitchenTicketCommand(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(ProductionStatus.CANCELLED.name());
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Rejects cancelling outside the window with CONFLICT")
    void givenReadyTicket_whenCancelling_thenReturnConflict() {
        when(persistence.findById(any()))
            .thenReturn(Optional.of(aQueuedTicket().withStatus(ProductionStatus.READY).build()));

        Result<KitchenTicketResponse> result = useCase.execute(new CancelKitchenTicketCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(KitchenErrorCodes.KITCHEN_CANCEL_NOT_ALLOWED.code());
        verify(persistence, never()).save(any());
    }
}
