package com.pizzify.payment.application.fail;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface FailPaymentUseCase extends CommandUseCase<FailPaymentCommand, PaymentResponse> {
}
