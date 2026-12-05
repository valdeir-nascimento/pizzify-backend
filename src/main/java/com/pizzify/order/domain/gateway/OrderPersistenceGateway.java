package com.pizzify.order.domain.gateway;

import com.pizzify.order.domain.aggregate.Order;
import com.pizzify.order.domain.aggregate.OrderId;

import java.util.Optional;

public interface OrderPersistenceGateway {

    Order save(Order order);

    Optional<Order> findById(OrderId id);
}
