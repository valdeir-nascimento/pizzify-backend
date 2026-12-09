package com.pizzify.payment.support;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.payment.domain.aggregate.Payment;
import com.pizzify.payment.domain.aggregate.PaymentId;
import com.pizzify.payment.domain.enums.PaymentMethod;
import com.pizzify.payment.domain.enums.PaymentStatus;
import com.pizzify.payment.domain.valueobject.Money;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Test Data Builder do agregado {@link Payment}: monta um pagamento já existente (reconstituído) com um
 * snapshot válido e marcos de tempo coerentes com o {@code status} escolhido, sobrescritos de forma fluente
 * só onde o teste se importa (ex.: {@code aPendingPayment().build()}).
 */
public final class PaymentTestDataBuilder {

    private PaymentId id = PaymentId.newId();
    private UUID orderId = UUID.randomUUID();
    private Money amount = defaultAmount();
    private PaymentMethod method = PaymentMethod.PIX;
    private PaymentStatus status = PaymentStatus.PENDING;
    private String failureReason = null;
    private String refundReason = null;
    private Instant registeredAt = Instant.now();
    private Instant paidAt = null;
    private Instant failedAt = null;
    private Instant refundedAt = null;

    private PaymentTestDataBuilder() {
    }

    public static PaymentTestDataBuilder aPendingPayment() {
        return new PaymentTestDataBuilder();
    }

    public static PaymentTestDataBuilder aPaidPayment() {
        return new PaymentTestDataBuilder().withStatus(PaymentStatus.PAID);
    }

    public static PaymentTestDataBuilder aFailedPayment() {
        return new PaymentTestDataBuilder().withStatus(PaymentStatus.FAILED);
    }

    public static PaymentTestDataBuilder aRefundedPayment() {
        return new PaymentTestDataBuilder().withStatus(PaymentStatus.REFUNDED);
    }

    public static Money defaultAmount() {
        return Money.of(new BigDecimal("79.80"));
    }

    public PaymentTestDataBuilder withId(final PaymentId id) {
        this.id = id;
        return this;
    }

    public PaymentTestDataBuilder withOrderId(final UUID orderId) {
        this.orderId = orderId;
        return this;
    }

    public PaymentTestDataBuilder withAmount(final Money amount) {
        this.amount = amount;
        return this;
    }

    public PaymentTestDataBuilder withMethod(final PaymentMethod method) {
        this.method = method;
        return this;
    }

    public PaymentTestDataBuilder withFailureReason(final String failureReason) {
        this.failureReason = failureReason;
        return this;
    }

    public PaymentTestDataBuilder withStatus(final PaymentStatus status) {
        this.status = status;
        final Instant now = Instant.now();
        switch (status) {
            case PENDING -> {
                this.paidAt = null;
                this.failedAt = null;
                this.refundedAt = null;
                this.failureReason = null;
                this.refundReason = null;
            }
            case PAID -> {
                this.paidAt = now;
                this.failedAt = null;
                this.refundedAt = null;
                this.failureReason = null;
                this.refundReason = null;
            }
            case FAILED -> {
                this.paidAt = null;
                this.failedAt = now;
                this.refundedAt = null;
                this.failureReason = this.failureReason == null ? "Cartão recusado" : this.failureReason;
                this.refundReason = null;
            }
            case REFUNDED -> {
                this.paidAt = now;
                this.failedAt = null;
                this.refundedAt = now;
                this.failureReason = null;
                this.refundReason = "Pedido cancelado";
            }
        }
        return this;
    }

    public Payment build() {
        return Payment.builder()
            .id(id)
            .orderId(orderId)
            .amount(amount)
            .method(method)
            .status(status)
            .failureReason(failureReason)
            .refundReason(refundReason)
            .registeredAt(registeredAt)
            .paidAt(paidAt)
            .failedAt(failedAt)
            .refundedAt(refundedAt)
            .build();
    }

    public PaymentResponse buildResponse() {
        return PaymentResponse.from(build());
    }
}
