package com.pizzify.payment.domain.gateway;

import com.pizzify.payment.domain.aggregate.Payment;
import com.pizzify.payment.domain.enums.PaymentMethod;
import com.pizzify.payment.domain.enums.PaymentStatus;

import java.util.List;

public interface PaymentQueryGateway {

    List<Payment> findAll(PaymentStatus status, PaymentMethod method, int page, int size);

    long count(PaymentStatus status, PaymentMethod method);
}
