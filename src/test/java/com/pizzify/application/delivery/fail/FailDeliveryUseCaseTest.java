package com.pizzify.application.delivery.fail;

import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.delivery.application.fail.FailDeliveryCommand;
import com.pizzify.delivery.application.fail.FailDeliveryUseCaseImpl;
import com.pizzify.delivery.domain.enums.DeliveryErrorCodes;
import com.pizzify.delivery.domain.enums.DeliveryStatus;
import com.pizzify.delivery.domain.gateway.DeliveryPersistenceGateway;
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

import static com.pizzify.delivery.support.DeliveryTestDataBuilder.anAwaitingDispatchDelivery;
import static com.pizzify.delivery.support.DeliveryTestDataBuilder.anEnRouteDelivery;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("FailDeliveryUseCase")
class FailDeliveryUseCaseTest {

    @Mock
    DeliveryPersistenceGateway persistence;

    FailDeliveryUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new FailDeliveryUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the delivery does not exist")
    void givenMissingDelivery_whenFailing_thenReturnNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<DeliveryResponse> result = useCase.execute(new FailDeliveryCommand(UUID.randomUUID(), "Cliente ausente"));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Fails an EN_ROUTE delivery stamping the reason")
    void givenEnRouteDelivery_whenFailing_thenFailed() {
        when(persistence.findById(any())).thenReturn(Optional.of(anEnRouteDelivery().build()));

        Result<DeliveryResponse> result = useCase.execute(new FailDeliveryCommand(UUID.randomUUID(), "Endereço não localizado"));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(DeliveryStatus.FAILED.name());
        assertThat(result.value().failureReason()).isEqualTo("Endereço não localizado");
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Rejects failing without a reason")
    void givenEnRouteDelivery_whenFailingWithoutReason_thenReturnValidation() {
        when(persistence.findById(any())).thenReturn(Optional.of(anEnRouteDelivery().build()));

        Result<DeliveryResponse> result = useCase.execute(new FailDeliveryCommand(UUID.randomUUID(), "  "));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("reason");
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects failing a delivery that is not EN_ROUTE with CONFLICT")
    void givenAwaitingDelivery_whenFailing_thenReturnConflict() {
        when(persistence.findById(any())).thenReturn(Optional.of(anAwaitingDispatchDelivery().build()));

        Result<DeliveryResponse> result = useCase.execute(new FailDeliveryCommand(UUID.randomUUID(), "Cliente ausente"));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(DeliveryErrorCodes.DELIVERY_TRANSITION_INVALID.code());
        verify(persistence, never()).save(any());
    }
}
