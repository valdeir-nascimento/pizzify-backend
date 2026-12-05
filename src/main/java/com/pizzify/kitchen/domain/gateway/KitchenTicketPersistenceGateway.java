package com.pizzify.kitchen.domain.gateway;

import com.pizzify.kitchen.domain.aggregate.KitchenTicket;
import com.pizzify.kitchen.domain.aggregate.KitchenTicketId;

import java.util.Optional;
import java.util.UUID;

public interface KitchenTicketPersistenceGateway {

    KitchenTicket save(KitchenTicket ticket);

    Optional<KitchenTicket> findById(KitchenTicketId id);

    Optional<KitchenTicket> findByOrderId(UUID orderId);

    boolean existsByOrderId(UUID orderId);
}
