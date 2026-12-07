package com.pizzify.payment.application.retrieve.getbyorder;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetPaymentByOrderUseCase extends QueryUseCase<GetPaymentByOrderQuery, PaymentResponse> {
}
