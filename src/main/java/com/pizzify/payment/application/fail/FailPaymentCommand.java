package com.pizzify.payment.application.fail;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record FailPaymentCommand(UUID id, String reason) implements Command<PaymentResponse> {
}
