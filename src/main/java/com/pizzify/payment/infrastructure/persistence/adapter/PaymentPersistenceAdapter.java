package com.pizzify.payment.infrastructure.persistence.adapter;

import com.pizzify.payment.domain.aggregate.Payment;
import com.pizzify.payment.domain.aggregate.PaymentId;
import com.pizzify.payment.domain.gateway.PaymentPersistenceGateway;
import com.pizzify.payment.infrastructure.persistence.entity.PaymentJpaEntity;
import com.pizzify.payment.infrastructure.persistence.mapper.PaymentPersistenceMapper;
import com.pizzify.payment.infrastructure.persistence.repository.PaymentJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class PaymentPersistenceAdapter implements PaymentPersistenceGateway {

    private final PaymentJpaRepository paymentJpaRepository;
    private final PaymentPersistenceMapper mapper;

    @Override
    public Payment save(final Payment payment) {
        final PaymentJpaEntity entity = paymentJpaRepository.findById(payment.getId().getValue())
            .map(managed -> {
                mapper.apply(payment, managed);
                return managed;
            })
            .orElseGet(() -> mapper.from(payment));
        paymentJpaRepository.save(entity);
        return payment;
    }

    @Override
    public Optional<Payment> findById(final PaymentId id) {
        return paymentJpaRepository.findById(id.getValue()).map(mapper::toDomain);
    }

    @Override
    public Optional<Payment> findByOrderId(final UUID orderId) {
        return paymentJpaRepository.findByOrderId(orderId).map(mapper::toDomain);
    }

    @Override
    public boolean existsByOrderId(final UUID orderId) {
        return paymentJpaRepository.existsByOrderId(orderId);
    }
}
