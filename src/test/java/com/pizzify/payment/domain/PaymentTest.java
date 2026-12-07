package com.pizzify.payment.domain;

import com.pizzify.payment.domain.aggregate.Payment;
import com.pizzify.payment.domain.enums.PaymentErrorCodes;
import com.pizzify.payment.domain.enums.PaymentMethod;
import com.pizzify.payment.domain.enums.PaymentStatus;
import com.pizzify.payment.domain.valueobject.Money;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static com.pizzify.payment.support.PaymentTestDataBuilder.aFailedPayment;
import static com.pizzify.payment.support.PaymentTestDataBuilder.aPaidPayment;
import static com.pizzify.payment.support.PaymentTestDataBuilder.aPendingPayment;
import static com.pizzify.payment.support.PaymentTestDataBuilder.aRefundedPayment;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Payment aggregate")
class PaymentTest {

    @Test
    @DisplayName("Registers a payment born PENDING with the snapshot and registeredAt stamped")
    void givenResolvedCharge_whenRegistering_thenPending() {
        UUID orderId = UUID.randomUUID();
        Money amount = Money.of(new BigDecimal("79.80"));

        Payment payment = Payment.register(orderId, amount, PaymentMethod.PIX);

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(payment.getOrderId()).isEqualTo(orderId);
        assertThat(payment.getAmount()).isEqualTo(amount);
        assertThat(payment.getMethod()).isEqualTo(PaymentMethod.PIX);
        assertThat(payment.getRegisteredAt()).isNotNull();
        assertThat(payment.getPaidAt()).isNull();
        assertThat(payment.getFailedAt()).isNull();
        assertThat(payment.getRefundedAt()).isNull();
        assertThat(payment.getFailureReason()).isNull();
        assertThat(payment.getRefundReason()).isNull();
    }

    @Test
    @DisplayName("Rejects registering with a negative amount")
    void givenNegativeAmount_whenRegistering_thenThrowAmountInvalid() {
        Money negative = Money.of(new BigDecimal("-1.00"));

        assertThatThrownBy(() -> Payment.register(UUID.randomUUID(), negative, PaymentMethod.CASH))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(PaymentErrorCodes.PAYMENT_AMOUNT_INVALID));
    }

    @Test
    @DisplayName("Rejects registering without a payment method")
    void givenNoMethod_whenRegistering_thenThrowMethodRequired() {
        assertThatThrownBy(() -> Payment.register(UUID.randomUUID(), Money.of(new BigDecimal("10.00")), null))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(PaymentErrorCodes.PAYMENT_METHOD_REQUIRED));
    }

    @Test
    @DisplayName("Confirms PENDING -> PAID stamping paidAt")
    void givenPendingPayment_whenConfirming_thenPaid() {
        Payment payment = aPendingPayment().build();

        payment.confirm();

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PAID);
        assertThat(payment.getPaidAt()).isNotNull();
    }

    @Test
    @DisplayName("Fails PENDING -> FAILED stamping failedAt and reason")
    void givenPendingPayment_whenFailing_thenFailedWithReason() {
        Payment payment = aPendingPayment().build();

        payment.fail("Cartão recusado");

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.FAILED);
        assertThat(payment.getFailedAt()).isNotNull();
        assertThat(payment.getFailureReason()).isEqualTo("Cartão recusado");
    }

    @Test
    @DisplayName("Rejects failing without a reason")
    void givenPendingPayment_whenFailingWithoutReason_thenThrowReasonRequired() {
        Payment payment = aPendingPayment().build();

        assertThatThrownBy(() -> payment.fail("  "))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(PaymentErrorCodes.PAYMENT_FAIL_REASON_REQUIRED));
    }

    @Test
    @DisplayName("Retries FAILED -> PENDING clearing the failure reason")
    void givenFailedPayment_whenRetrying_thenPendingAndReasonCleared() {
        Payment payment = aFailedPayment().build();

        payment.retry();

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(payment.getFailureReason()).isNull();
    }

    @Test
    @DisplayName("Refunds PAID -> REFUNDED stamping refundedAt and reason")
    void givenPaidPayment_whenRefunding_thenRefundedWithReason() {
        Payment payment = aPaidPayment().build();

        payment.refund("Pedido cancelado");

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.REFUNDED);
        assertThat(payment.getRefundedAt()).isNotNull();
        assertThat(payment.getRefundReason()).isEqualTo("Pedido cancelado");
    }

    @Test
    @DisplayName("Rejects refunding without a reason")
    void givenPaidPayment_whenRefundingWithoutReason_thenThrowReasonRequired() {
        Payment payment = aPaidPayment().build();

        assertThatThrownBy(() -> payment.refund(""))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(PaymentErrorCodes.PAYMENT_REFUND_REASON_REQUIRED));
    }

    @Test
    @DisplayName("Rejects confirming a payment that is not PENDING (out of order)")
    void givenPaidPayment_whenConfirming_thenThrowTransitionInvalid() {
        Payment payment = aPaidPayment().build();

        assertThatThrownBy(payment::confirm)
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(PaymentErrorCodes.PAYMENT_TRANSITION_INVALID));
    }

    @Test
    @DisplayName("Rejects retrying a payment that is not FAILED")
    void givenPendingPayment_whenRetrying_thenThrowTransitionInvalid() {
        Payment payment = aPendingPayment().build();

        assertThatThrownBy(payment::retry)
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(PaymentErrorCodes.PAYMENT_TRANSITION_INVALID));
    }

    @Test
    @DisplayName("Rejects refunding a payment that is not PAID")
    void givenPendingPayment_whenRefunding_thenThrowTransitionInvalid() {
        Payment payment = aPendingPayment().build();

        assertThatThrownBy(() -> payment.refund("qualquer"))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(PaymentErrorCodes.PAYMENT_TRANSITION_INVALID));
    }

    @Test
    @DisplayName("Rejects any transition from the terminal REFUNDED state")
    void givenRefundedPayment_whenOperating_thenThrowTransitionInvalid() {
        assertThatThrownBy(() -> aRefundedPayment().build().confirm()).isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> aRefundedPayment().build().fail("x")).isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> aRefundedPayment().build().retry()).isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> aRefundedPayment().build().refund("x")).isInstanceOf(DomainException.class);
    }

    @Test
    @DisplayName("REFUNDED is the only terminal status")
    void refundedIsTheOnlyTerminalStatus() {
        assertThat(PaymentStatus.REFUNDED.isTerminal()).isTrue();
        assertThat(PaymentStatus.PENDING.isTerminal()).isFalse();
        assertThat(PaymentStatus.PAID.isTerminal()).isFalse();
        assertThat(PaymentStatus.FAILED.isTerminal()).isFalse();
    }
}
