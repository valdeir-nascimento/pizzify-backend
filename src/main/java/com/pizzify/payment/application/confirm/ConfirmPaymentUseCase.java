package com.pizzify.payment.application.confirm;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface ConfirmPaymentUseCase extends CommandUseCase<ConfirmPaymentCommand, PaymentResponse> {
}
