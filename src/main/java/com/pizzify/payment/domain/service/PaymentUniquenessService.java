package com.pizzify.payment.domain.service;

import com.pizzify.payment.domain.enums.PaymentErrorCodes;
import com.pizzify.payment.domain.gateway.PaymentPersistenceGateway;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.UUID;

/**
 * Garante a invariante "um pagamento por pedido" (PAY-REGISTER-001) no registro: recusa quando já existe
 * pagamento para o pedido. Rede de segurança adicional é o índice único {@code ux_payment_order_id}.
 */
public class PaymentUniquenessService {

    private final PaymentPersistenceGateway persistence;

    public PaymentUniquenessService(final PaymentPersistenceGateway persistence) {
        this.persistence = persistence;
    }

    /**
     * @throws DomainException quando já existe pagamento para o pedido ({@code payment.already_exists}).
     */
    public void requireNoPaymentFor(final UUID orderId) {
        if (persistence.existsByOrderId(orderId)) {
            throw DomainException.with(ErrorMessage.of(
                PaymentErrorCodes.PAYMENT_ALREADY_EXISTS, "Já existe pagamento para este pedido.", "orderId"));
        }
    }
}
