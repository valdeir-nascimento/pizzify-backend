package com.pizzify.payment.application.retrieve.get;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetPaymentByIdUseCase extends QueryUseCase<GetPaymentByIdQuery, PaymentResponse> {
}
