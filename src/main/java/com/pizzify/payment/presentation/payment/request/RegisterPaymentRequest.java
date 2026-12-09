package com.pizzify.payment.presentation.payment.request;

import com.pizzify.payment.application.register.RegisterPaymentCommand;
import com.pizzify.payment.domain.enums.PaymentMethod;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RegisterPaymentRequest(
    @NotNull(message = "O pedido é obrigatório.")
    UUID orderId,

    @NotNull(message = "A forma de pagamento é obrigatória.")
    PaymentMethod method) {

    public RegisterPaymentCommand from() {
        return new RegisterPaymentCommand(orderId, method);
    }
}
