package com.pizzify.inventory.domain.gateway;

import com.pizzify.inventory.domain.aggregate.OrderConsumption;

import java.util.Optional;
import java.util.UUID;

public interface OrderConsumptionPersistenceGateway {

    OrderConsumption save(OrderConsumption consumption);

    Optional<OrderConsumption> findByOrderId(UUID orderId);

    boolean existsByOrderId(UUID orderId);
}
