package com.pizzify.application.payment.refund;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.payment.application.refund.RefundPaymentCommand;
import com.pizzify.payment.application.refund.RefundPaymentUseCaseImpl;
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
import static com.pizzify.payment.support.PaymentTestDataBuilder.aRefundedPayment;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RefundPaymentUseCase")
class RefundPaymentUseCaseTest {

    @Mock
    PaymentPersistenceGateway persistence;

    RefundPaymentUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new RefundPaymentUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the payment does not exist")
    void givenMissingPayment_whenRefunding_thenReturnNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<PaymentResponse> result = useCase.execute(new RefundPaymentCommand(UUID.randomUUID(), "Pedido cancelado"));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Refunds a PAID payment -> REFUNDED stamping the reason")
    void givenPaidPayment_whenRefunding_thenRefunded() {
        when(persistence.findById(any())).thenReturn(Optional.of(aPaidPayment().build()));

        Result<PaymentResponse> result = useCase.execute(new RefundPaymentCommand(UUID.randomUUID(), "Pedido cancelado"));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(PaymentStatus.REFUNDED.name());
        assertThat(result.value().refundReason()).isEqualTo("Pedido cancelado");
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Rejects refunding without a reason")
    void givenPaidPayment_whenRefundingWithoutReason_thenReturnValidation() {
        when(persistence.findById(any())).thenReturn(Optional.of(aPaidPayment().build()));

        Result<PaymentResponse> result = useCase.execute(new RefundPaymentCommand(UUID.randomUUID(), ""));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("reason");
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects refunding a payment that is not PAID with CONFLICT")
    void givenPendingPayment_whenRefunding_thenReturnConflict() {
        when(persistence.findById(any())).thenReturn(Optional.of(aPendingPayment().build()));

        Result<PaymentResponse> result = useCase.execute(new RefundPaymentCommand(UUID.randomUUID(), "x"));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(PaymentErrorCodes.PAYMENT_TRANSITION_INVALID.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects operating a terminal REFUNDED payment with CONFLICT")
    void givenRefundedPayment_whenRefunding_thenReturnConflict() {
        when(persistence.findById(any())).thenReturn(Optional.of(aRefundedPayment().build()));

        Result<PaymentResponse> result = useCase.execute(new RefundPaymentCommand(UUID.randomUUID(), "x"));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(PaymentErrorCodes.PAYMENT_TRANSITION_INVALID.code());
        verify(persistence, never()).save(any());
    }
}
