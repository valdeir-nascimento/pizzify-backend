package com.pizzify.payment.presentation.payment.request;

import com.pizzify.payment.application.register.RegisterPaymentCommand;
import com.pizzify.payment.domain.enums.PaymentMethod;

import java.util.UUID;

public record RegisterPaymentRequest(UUID orderId, PaymentMethod method) {

    public RegisterPaymentCommand from() {
        return new RegisterPaymentCommand(orderId, method);
    }
}
