package com.pizzify.kitchen.domain.gateway;

import com.pizzify.kitchen.domain.aggregate.KitchenTicket;
import com.pizzify.kitchen.domain.enums.ProductionStatus;

import java.util.List;

public interface KitchenTicketQueryGateway {
    List<KitchenTicket> findQueue(ProductionStatus status, int page, int size);

    long count(ProductionStatus status);
}
