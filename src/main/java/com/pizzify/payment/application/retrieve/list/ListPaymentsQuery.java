package com.pizzify.payment.application.retrieve.list;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.payment.domain.enums.PaymentMethod;
import com.pizzify.payment.domain.enums.PaymentStatus;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Query;

public record ListPaymentsQuery(int page, int size, PaymentStatus status, PaymentMethod method)
    implements Query<PageResult<PaymentResponse>> {
}
