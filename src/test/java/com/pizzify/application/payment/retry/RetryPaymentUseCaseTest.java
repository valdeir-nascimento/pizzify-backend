package com.pizzify.application.payment.retry;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.payment.application.retry.RetryPaymentCommand;
import com.pizzify.payment.application.retry.RetryPaymentUseCaseImpl;
import com.pizzify.payment.domain.enums.PaymentErrorCodes;
import com.pizzify.payment.domain.enums.PaymentStatus;
import com.pizzify.payment.domain.gateway.PaymentPersistenceGateway;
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

import static com.pizzify.payment.support.PaymentTestDataBuilder.aFailedPayment;
import static com.pizzify.payment.support.PaymentTestDataBuilder.aPendingPayment;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RetryPaymentUseCase")
class RetryPaymentUseCaseTest {

    @Mock
    PaymentPersistenceGateway persistence;

    RetryPaymentUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new RetryPaymentUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the payment does not exist")
    void givenMissingPayment_whenRetrying_thenReturnNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<PaymentResponse> result = useCase.execute(new RetryPaymentCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Retries a FAILED payment -> PENDING clearing the failure reason")
    void givenFailedPayment_whenRetrying_thenPending() {
        when(persistence.findById(any())).thenReturn(Optional.of(aFailedPayment().build()));

        Result<PaymentResponse> result = useCase.execute(new RetryPaymentCommand(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(PaymentStatus.PENDING.name());
        assertThat(result.value().failureReason()).isNull();
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Rejects retrying a payment that is not FAILED with CONFLICT")
    void givenPendingPayment_whenRetrying_thenReturnConflict() {
        when(persistence.findById(any())).thenReturn(Optional.of(aPendingPayment().build()));

        Result<PaymentResponse> result = useCase.execute(new RetryPaymentCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(PaymentErrorCodes.PAYMENT_TRANSITION_INVALID.code());
        verify(persistence, never()).save(any());
    }
}
