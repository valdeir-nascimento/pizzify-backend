package com.pizzify.delivery.domain.service;

import com.pizzify.delivery.domain.enums.DeliveryErrorCodes;
import com.pizzify.delivery.domain.gateway.DeliveryPersistenceGateway;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.UUID;

/**
 * Garante a invariante "uma entrega por pedido" (DEL-REGISTER-001) no registro: recusa quando já existe
 * entrega para o pedido. Rede de segurança adicional é o índice único {@code ux_delivery_order_id}.
 */
public class DeliveryUniquenessService {

    private final DeliveryPersistenceGateway persistence;

    public DeliveryUniquenessService(final DeliveryPersistenceGateway persistence) {
        this.persistence = persistence;
    }

    /**
     * @throws DomainException quando já existe entrega para o pedido ({@code delivery.already_exists}).
     */
    public void requireNoDeliveryFor(final UUID orderId) {
        if (persistence.existsByOrderId(orderId)) {
            throw DomainException.with(ErrorMessage.of(
                DeliveryErrorCodes.DELIVERY_ALREADY_EXISTS, "Já existe entrega para este pedido.", "orderId"));
        }
    }
}
