package com.pizzify.application.payment.fail;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.payment.application.fail.FailPaymentCommand;
import com.pizzify.payment.application.fail.FailPaymentUseCaseImpl;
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

import static com.pizzify.payment.support.PaymentTestDataBuilder.aPaidPayment;
import static com.pizzify.payment.support.PaymentTestDataBuilder.aPendingPayment;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("FailPaymentUseCase")
class FailPaymentUseCaseTest {

    @Mock
    PaymentPersistenceGateway persistence;

    FailPaymentUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new FailPaymentUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the payment does not exist")
    void givenMissingPayment_whenFailing_thenReturnNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<PaymentResponse> result = useCase.execute(new FailPaymentCommand(UUID.randomUUID(), "Cartão recusado"));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Fails a PENDING payment stamping the reason")
    void givenPendingPayment_whenFailing_thenFailed() {
        when(persistence.findById(any())).thenReturn(Optional.of(aPendingPayment().build()));

        Result<PaymentResponse> result = useCase.execute(new FailPaymentCommand(UUID.randomUUID(), "Cartão recusado"));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(PaymentStatus.FAILED.name());
        assertThat(result.value().failureReason()).isEqualTo("Cartão recusado");
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Rejects failing without a reason")
    void givenPendingPayment_whenFailingWithoutReason_thenReturnValidation() {
        when(persistence.findById(any())).thenReturn(Optional.of(aPendingPayment().build()));

        Result<PaymentResponse> result = useCase.execute(new FailPaymentCommand(UUID.randomUUID(), "  "));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("reason");
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects failing a payment that is not PENDING with CONFLICT")
    void givenPaidPayment_whenFailing_thenReturnConflict() {
        when(persistence.findById(any())).thenReturn(Optional.of(aPaidPayment().build()));

        Result<PaymentResponse> result = useCase.execute(new FailPaymentCommand(UUID.randomUUID(), "Cartão recusado"));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(PaymentErrorCodes.PAYMENT_TRANSITION_INVALID.code());
        verify(persistence, never()).save(any());
    }
}
