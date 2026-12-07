package com.pizzify.payment.domain.gateway;

import com.pizzify.payment.domain.aggregate.Payment;
import com.pizzify.payment.domain.aggregate.PaymentId;

import java.util.Optional;
import java.util.UUID;

public interface PaymentPersistenceGateway {

    Payment save(Payment payment);

    Optional<Payment> findById(PaymentId id);

    Optional<Payment> findByOrderId(UUID orderId);

    boolean existsByOrderId(UUID orderId);
}
