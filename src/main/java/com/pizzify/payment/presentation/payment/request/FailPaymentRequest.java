package com.pizzify.payment.presentation.payment.request;

import com.pizzify.payment.application.fail.FailPaymentCommand;

import java.util.UUID;

public record FailPaymentRequest(String reason) {

    public FailPaymentCommand from(final UUID paymentId) {
        return new FailPaymentCommand(paymentId, reason);
    }
}
