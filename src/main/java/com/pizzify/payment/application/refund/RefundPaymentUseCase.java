package com.pizzify.payment.application.refund;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface RefundPaymentUseCase extends CommandUseCase<RefundPaymentCommand, PaymentResponse> {
}
