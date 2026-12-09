package com.pizzify.payment.domain.aggregate;

import com.pizzify.payment.domain.enums.PaymentMethod;
import com.pizzify.payment.domain.enums.PaymentStatus;
import com.pizzify.payment.domain.valueobject.Money;

import java.time.Instant;
import java.util.UUID;

public final class PaymentBuilder {

    private PaymentId id;
    private UUID orderId;
    private Money amount;
    private PaymentMethod method;
    private PaymentStatus status;
    private String failureReason;
    private String refundReason;
    private Instant registeredAt;
    private Instant paidAt;
    private Instant failedAt;
    private Instant refundedAt;

    PaymentBuilder() {
    }

    public PaymentBuilder id(final PaymentId id) {
        this.id = id;
        return this;
    }

    public PaymentBuilder orderId(final UUID orderId) {
        this.orderId = orderId;
        return this;
    }

    public PaymentBuilder amount(final Money amount) {
        this.amount = amount;
        return this;
    }

    public PaymentBuilder method(final PaymentMethod method) {
        this.method = method;
        return this;
    }

    public PaymentBuilder status(final PaymentStatus status) {
        this.status = status;
        return this;
    }

    public PaymentBuilder failureReason(final String failureReason) {
        this.failureReason = failureReason;
        return this;
    }

    public PaymentBuilder refundReason(final String refundReason) {
        this.refundReason = refundReason;
        return this;
    }

    public PaymentBuilder registeredAt(final Instant registeredAt) {
        this.registeredAt = registeredAt;
        return this;
    }

    public PaymentBuilder paidAt(final Instant paidAt) {
        this.paidAt = paidAt;
        return this;
    }

    public PaymentBuilder failedAt(final Instant failedAt) {
        this.failedAt = failedAt;
        return this;
    }

    public PaymentBuilder refundedAt(final Instant refundedAt) {
        this.refundedAt = refundedAt;
        return this;
    }

    public Payment build() {
        return new Payment(
            id,
            orderId,
            amount,
            method,
            status,
            failureReason,
            refundReason,
            registeredAt,
            paidAt,
            failedAt,
            refundedAt
        );
    }
}
