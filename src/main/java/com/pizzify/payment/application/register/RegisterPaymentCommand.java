package com.pizzify.payment.application.register;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.payment.domain.enums.PaymentMethod;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record RegisterPaymentCommand(UUID orderId, PaymentMethod method) implements Command<PaymentResponse> {
}
