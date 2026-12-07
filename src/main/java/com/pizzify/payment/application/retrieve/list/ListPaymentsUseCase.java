package com.pizzify.payment.application.retrieve.list;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.QueryUseCase;

public interface ListPaymentsUseCase extends QueryUseCase<ListPaymentsQuery, PageResult<PaymentResponse>> {
}
