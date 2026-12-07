package com.pizzify.delivery.domain.gateway;

import com.pizzify.delivery.domain.aggregate.Courier;

import java.util.List;

public interface CourierQueryGateway {
    List<Courier> findAll(int page, int size);

    long count();
}
