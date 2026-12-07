package com.pizzify.kitchen.domain.service;

import com.pizzify.kitchen.domain.enums.KitchenErrorCodes;
import com.pizzify.kitchen.domain.gateway.KitchenTicketPersistenceGateway;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.UUID;

/**
 * Garante a invariante "uma comanda por pedido" (KIT-OPEN-001) na abertura: recusa quando já existe
 * comanda para o pedido. Uma rede de segurança adicional é o índice único {@code ux_kitchen_ticket_order_id}.
 */
public class TicketUniquenessService {

    private final KitchenTicketPersistenceGateway persistence;

    public TicketUniquenessService(final KitchenTicketPersistenceGateway persistence) {
        this.persistence = persistence;
    }

    /**
     * @throws DomainException quando já existe comanda para o pedido ({@code kitchen.ticket.already_exists}).
     */
    public void requireNoTicketFor(final UUID orderId) {
        if (persistence.existsByOrderId(orderId)) {
            throw DomainException.with(ErrorMessage.of(
                KitchenErrorCodes.KITCHEN_TICKET_ALREADY_EXISTS, "Já existe comanda para este pedido.", "orderId"));
        }
    }
}
