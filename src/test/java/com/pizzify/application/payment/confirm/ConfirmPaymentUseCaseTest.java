package com.pizzify.application.payment.confirm;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.payment.application.confirm.ConfirmPaymentCommand;
import com.pizzify.payment.application.confirm.ConfirmPaymentUseCaseImpl;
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
@DisplayName("ConfirmPaymentUseCase")
class ConfirmPaymentUseCaseTest {

    @Mock
    PaymentPersistenceGateway persistence;

    ConfirmPaymentUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new ConfirmPaymentUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the payment does not exist")
    void givenMissingPayment_whenConfirming_thenReturnNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<PaymentResponse> result = useCase.execute(new ConfirmPaymentCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Confirms a PENDING payment -> PAID")
    void givenPendingPayment_whenConfirming_thenPaid() {
        when(persistence.findById(any())).thenReturn(Optional.of(aPendingPayment().build()));

        Result<PaymentResponse> result = useCase.execute(new ConfirmPaymentCommand(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(PaymentStatus.PAID.name());
        assertThat(result.value().paidAt()).isNotNull();
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Rejects confirming a payment that is not PENDING with CONFLICT")
    void givenPaidPayment_whenConfirming_thenReturnConflict() {
        when(persistence.findById(any())).thenReturn(Optional.of(aPaidPayment().build()));

        Result<PaymentResponse> result = useCase.execute(new ConfirmPaymentCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(PaymentErrorCodes.PAYMENT_TRANSITION_INVALID.code());
        verify(persistence, never()).save(any());
    }
}
