package com.pizzify.payment.presentation.payment.request;

import com.pizzify.payment.application.fail.FailPaymentCommand;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record FailPaymentRequest(
    @NotBlank(message = "O motivo da falha é obrigatório.")
    String reason) {

    public FailPaymentCommand from(final UUID paymentId) {
        return new FailPaymentCommand(paymentId, reason);
    }
}
