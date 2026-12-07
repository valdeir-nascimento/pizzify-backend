package com.pizzify.payment.application.retry;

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
 * Retenta um pagamento que falhou ({@code FAILED → PENDING}), reaproveitando o mesmo registro e limpando o
 * motivo da falha.
 */
@Service
@RequiredArgsConstructor
public class RetryPaymentUseCaseImpl implements RetryPaymentUseCase {

    private final PaymentPersistenceGateway persistence;

    @Override
    @Transactional
    public Result<PaymentResponse> execute(final RetryPaymentCommand command) {
        return persistence.findById(PaymentId.of(command.id()))
            .map(this::retry)
            .orElseGet(() -> Result.failure(PaymentRefusals.paymentNotFound()));
    }

    private Result<PaymentResponse> retry(final Payment payment) {
        final Notification notification = Notification.create();
        notification.validate(() -> {
            payment.retry();
            return payment;
        });
        if (notification.hasErrors()) {
            return Result.failure(PaymentRefusals.from(notification));
        }
        persistence.save(payment);
        return Result.success(PaymentResponse.from(payment));
    }
}
