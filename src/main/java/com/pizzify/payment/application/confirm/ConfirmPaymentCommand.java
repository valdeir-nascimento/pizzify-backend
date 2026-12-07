package com.pizzify.payment.application.confirm;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record ConfirmPaymentCommand(UUID id) implements Command<PaymentResponse> {
}
