package com.pizzify.delivery.domain.gateway;

import com.pizzify.delivery.domain.aggregate.Delivery;
import com.pizzify.delivery.domain.enums.DeliveryStatus;

import java.util.List;
import java.util.UUID;

public interface DeliveryQueryGateway {

    List<Delivery> findAll(DeliveryStatus status, UUID courierId, int page, int size);

    long count(DeliveryStatus status, UUID courierId);
}
