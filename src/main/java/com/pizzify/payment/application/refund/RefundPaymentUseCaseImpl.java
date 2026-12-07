package com.pizzify.payment.application.refund;

import com.pizzify.payment.application.common.PaymentRefusals;
import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.payment.domain.aggregate.Payment;
import com.pizzify.payment.domain.aggregate.PaymentId;
import com.pizzify.payment.domain.gateway.PaymentPersistenceGateway;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Estorna um pagamento pago ({@code PAID → REFUNDED}, com motivo), a qualquer momento. Ortogonal:
 * <b>não</b> consulta nem toca o {@code order} (PAY-REFUND-001). {@code REFUNDED} é terminal.
 */
@Service
@RequiredArgsConstructor
public class RefundPaymentUseCaseImpl implements RefundPaymentUseCase {

    private final PaymentPersistenceGateway persistence;

    @Override
    @Transactional
    public Result<PaymentResponse> execute(final RefundPaymentCommand command) {
        return persistence.findById(PaymentId.of(command.id()))
            .map(payment -> refund(payment, command.reason()))
            .orElseGet(() -> Result.failure(PaymentRefusals.paymentNotFound()));
    }

    private Result<PaymentResponse> refund(final Payment payment, final String reason) {
        final Notification notification = Notification.create();
        notification.validate(() -> {
            payment.refund(reason);
            return payment;
        });
        if (notification.hasErrors()) {
            return Result.failure(PaymentRefusals.from(notification));
        }
        persistence.save(payment);
        return Result.success(PaymentResponse.from(payment));
    }
}
