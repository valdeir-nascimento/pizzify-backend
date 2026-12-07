package com.pizzify.delivery.domain.gateway;

import com.pizzify.delivery.domain.aggregate.Delivery;
import com.pizzify.delivery.domain.aggregate.DeliveryId;

import java.util.Optional;
import java.util.UUID;

public interface DeliveryPersistenceGateway {
    Delivery save(Delivery delivery);

    Optional<Delivery> findById(DeliveryId id);

    Optional<Delivery> findByOrderId(UUID orderId);

    boolean existsByOrderId(UUID orderId);
}
