package com.pizzify.payment.application.retrieve.get;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.shared.application.Query;

import java.util.UUID;

public record GetPaymentByIdQuery(UUID id) implements Query<PaymentResponse> {
}
