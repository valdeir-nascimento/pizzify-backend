package com.pizzify.payment.application.confirm;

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
 * Confirma um pagamento pendente ({@code PENDING → PAID}). Ortogonal: não toca o {@code order} — não há
 * porta de saída nem {@code try/catch}; a recusa do domínio vira {@code Result} via {@link PaymentRefusals}.
 */
@Service
@RequiredArgsConstructor
public class ConfirmPaymentUseCaseImpl implements ConfirmPaymentUseCase {

    private final PaymentPersistenceGateway persistence;

    @Override
    @Transactional
    public Result<PaymentResponse> execute(final ConfirmPaymentCommand command) {
        return persistence.findById(PaymentId.of(command.id()))
            .map(this::confirm)
            .orElseGet(() -> Result.failure(PaymentRefusals.paymentNotFound()));
    }

    private Result<PaymentResponse> confirm(final Payment payment) {
        final Notification notification = Notification.create();
        notification.validate(() -> {
            payment.confirm();
            return payment;
        });
        if (notification.hasErrors()) {
            return Result.failure(PaymentRefusals.from(notification));
        }
        persistence.save(payment);
        return Result.success(PaymentResponse.from(payment));
    }
}
