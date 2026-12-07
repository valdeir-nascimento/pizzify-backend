package com.pizzify.payment.application.refund;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record RefundPaymentCommand(UUID id, String reason) implements Command<PaymentResponse> {
}
