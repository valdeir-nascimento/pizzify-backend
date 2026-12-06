package com.pizzify.delivery.domain.gateway;

import com.pizzify.delivery.domain.aggregate.Courier;
import com.pizzify.delivery.domain.aggregate.CourierId;

import java.util.Optional;

public interface CourierPersistenceGateway {

    Courier save(Courier courier);

    Optional<Courier> findById(CourierId id);
}
