package com.pizzify.order.domain.gateway;

import com.pizzify.order.domain.aggregate.Order;
import com.pizzify.order.domain.enums.OrderStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface OrderQueryGateway {
    List<Order> findAll(UUID customerId, OrderStatus status, int page, int size);

    long count(UUID customerId, OrderStatus status);

    /**
     * Pedidos criados no intervalo {@code [from, to]} (inclusivo), para o relatório de vendas (008).
     */
    List<Order> findCreatedBetween(Instant from, Instant to);
}
