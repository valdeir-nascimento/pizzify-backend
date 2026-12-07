package com.pizzify.payment.application.common;

import com.pizzify.payment.domain.aggregate.Payment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * DTO de saída de um pagamento (contrato {@code payment-api.yaml}). Projeta o snapshot (valor líquido +
 * forma), o status e os marcos de tempo.
 */
public record PaymentResponse(
    UUID id,
    UUID orderId,
    BigDecimal amount,
    String method,
    String status,
    String failureReason,
    String refundReason,
    Instant registeredAt,
    Instant paidAt,
    Instant failedAt,
    Instant refundedAt
) {

    public static PaymentResponse from(final Payment payment) {
        return new PaymentResponse(
            payment.getId().getValue(),
            payment.getOrderId(),
            payment.getAmount().amount(),
            payment.getMethod().name(),
            payment.getStatus().name(),
            payment.getFailureReason(),
            payment.getRefundReason(),
            payment.getRegisteredAt(),
            payment.getPaidAt(),
            payment.getFailedAt(),
            payment.getRefundedAt()
        );
    }
}
