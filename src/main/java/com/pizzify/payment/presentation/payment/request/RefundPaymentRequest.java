package com.pizzify.payment.presentation.payment.request;

import com.pizzify.payment.application.refund.RefundPaymentCommand;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record RefundPaymentRequest(
    @NotBlank(message = "O motivo do estorno é obrigatório.")
    String reason) {

    public RefundPaymentCommand from(final UUID paymentId) {
        return new RefundPaymentCommand(paymentId, reason);
    }
}
