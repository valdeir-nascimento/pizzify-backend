package com.pizzify.payment.application.retry;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record RetryPaymentCommand(UUID id) implements Command<PaymentResponse> {
}
