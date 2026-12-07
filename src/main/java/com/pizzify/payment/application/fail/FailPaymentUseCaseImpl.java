package com.pizzify.payment.application.fail;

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
 * Registra a falha de um pagamento pendente ({@code PENDING → FAILED}, com motivo). Fica retentáve via
 * {@link com.pizzify.payment.application.retry.RetryPaymentUseCase}.
 */
@Service
@RequiredArgsConstructor
public class FailPaymentUseCaseImpl implements FailPaymentUseCase {

    private final PaymentPersistenceGateway persistence;

    @Override
    @Transactional
    public Result<PaymentResponse> execute(final FailPaymentCommand command) {
        return persistence.findById(PaymentId.of(command.id()))
            .map(payment -> fail(payment, command.reason()))
            .orElseGet(() -> Result.failure(PaymentRefusals.paymentNotFound()));
    }

    private Result<PaymentResponse> fail(final Payment payment, final String reason) {
        final Notification notification = Notification.create();
        notification.validate(() -> {
            payment.fail(reason);
            return payment;
        });
        if (notification.hasErrors()) {
            return Result.failure(PaymentRefusals.from(notification));
        }
        persistence.save(payment);
        return Result.success(PaymentResponse.from(payment));
    }
}
