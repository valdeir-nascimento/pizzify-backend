package com.pizzify.payment.infrastructure.persistence.mapper;

import com.pizzify.payment.domain.aggregate.Payment;
import com.pizzify.payment.domain.aggregate.PaymentId;
import com.pizzify.payment.domain.valueobject.Money;
import com.pizzify.payment.infrastructure.persistence.entity.PaymentJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class PaymentPersistenceMapper {

    public Payment toDomain(final PaymentJpaEntity entity) {
        return Payment.builder()
            .id(PaymentId.of(entity.getId()))
            .orderId(entity.getOrderId())
            .amount(Money.ofTrusted(entity.getAmount()))
            .method(entity.getMethod())
            .status(entity.getStatus())
            .failureReason(entity.getFailureReason())
            .refundReason(entity.getRefundReason())
            .registeredAt(entity.getRegisteredAt())
            .paidAt(entity.getPaidAt())
            .failedAt(entity.getFailedAt())
            .refundedAt(entity.getRefundedAt())
            .build();
    }

    public PaymentJpaEntity from(final Payment payment) {
        final PaymentJpaEntity entity = new PaymentJpaEntity();
        apply(payment, entity);
        return entity;
    }

    public void apply(final Payment payment, final PaymentJpaEntity entity) {
        entity.setId(payment.getId().getValue());
        entity.setOrderId(payment.getOrderId());
        entity.setAmount(payment.getAmount().amount());
        entity.setMethod(payment.getMethod());
        entity.setStatus(payment.getStatus());
        entity.setFailureReason(payment.getFailureReason());
        entity.setRefundReason(payment.getRefundReason());
        entity.setRegisteredAt(payment.getRegisteredAt());
        entity.setPaidAt(payment.getPaidAt());
        entity.setFailedAt(payment.getFailedAt());
        entity.setRefundedAt(payment.getRefundedAt());
    }
}
