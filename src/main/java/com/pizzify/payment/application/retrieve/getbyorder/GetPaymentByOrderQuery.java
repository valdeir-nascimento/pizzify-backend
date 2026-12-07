package com.pizzify.payment.application.retrieve.getbyorder;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.shared.application.Query;

import java.util.UUID;

public record GetPaymentByOrderQuery(UUID orderId) implements Query<PaymentResponse> {
}
