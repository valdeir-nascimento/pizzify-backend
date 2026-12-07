package com.pizzify.payment.application.register;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface RegisterPaymentUseCase extends CommandUseCase<RegisterPaymentCommand, PaymentResponse> {
}
