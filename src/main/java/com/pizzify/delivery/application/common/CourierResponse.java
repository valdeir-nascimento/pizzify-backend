package com.pizzify.delivery.application.common;

import com.pizzify.delivery.domain.aggregate.Courier;

import java.util.UUID;

public record CourierResponse(UUID id, String name, String phone, boolean active) {

    public static CourierResponse from(final Courier courier) {
        return new CourierResponse(
            courier.getId().getValue(),
            courier.getName(),
            courier.getPhone(),
            courier.isActive());
    }
}
