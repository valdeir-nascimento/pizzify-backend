package com.pizzify.payment.application.register;

import com.pizzify.payment.application.common.PaymentRefusals;
import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.payment.domain.aggregate.Payment;
import com.pizzify.payment.domain.gateway.PaymentPersistenceGateway;
import com.pizzify.payment.domain.service.ChargeResolutionService;
import com.pizzify.payment.domain.service.PaymentUniquenessService;
import com.pizzify.payment.domain.service.ResolvedCharge;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Registra o pagamento de um pedido. Verifica a unicidade (um pagamento por pedido) e resolve o valor
 * devido na fronteira (total − desconto, pedido existe e não cancelado) sobre a ACL; monta o snapshot e
 * salva. É <b>ortogonal</b>: não escreve/sinaliza o {@code order} e <b>não usa {@code try/catch}</b> — as
 * recusas do domínio são absorvidas pelo {@link Notification} e traduzidas por {@link PaymentRefusals}. A
 * unicidade é checada primeiro e isolada, para que {@code payment.already_exists} (409) não se misture às
 * recusas de validação do pedido (422).
 */
@Service
@RequiredArgsConstructor
public class RegisterPaymentUseCaseImpl implements RegisterPaymentUseCase {

    private final PaymentPersistenceGateway persistence;
    private final ChargeResolutionService chargeResolution;
    private final PaymentUniquenessService uniqueness;

    @Override
    @Transactional
    public Result<PaymentResponse> execute(final RegisterPaymentCommand command) {
        final UUID orderId = command.orderId();
        final Notification notification = Notification.create();
        notification.validate(() -> {
            uniqueness.requireNoPaymentFor(orderId);
            return orderId;
        });

        if (notification.hasErrors()) {
            return Result.failure(PaymentRefusals.from(notification));
        }

        final ResolvedCharge resolved = notification.validate(() -> chargeResolution.resolve(orderId));
        if (notification.hasErrors()) {
            return Result.failure(PaymentRefusals.from(notification));
        }

        final Payment payment = notification.validate(() ->
            Payment.register(orderId, resolved.amount(), command.method()));

        if (notification.hasErrors()) {
            return Result.failure(PaymentRefusals.from(notification));
        }

        persistence.save(payment);
        return Result.success(PaymentResponse.from(payment));
    }
}
