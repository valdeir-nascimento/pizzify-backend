package com.pizzify.payment.application.retry;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface RetryPaymentUseCase extends CommandUseCase<RetryPaymentCommand, PaymentResponse> {
}
