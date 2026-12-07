package com.pizzify.delivery.application.common;

import com.pizzify.delivery.domain.valueobject.DeliveryAddressSnapshot;

public record DeliveryAddressResponse(
    String street,
    String number,
    String complement,
    String district,
    String city,
    String state,
    String zipCode
) {

    public static DeliveryAddressResponse from(final DeliveryAddressSnapshot address) {
        return new DeliveryAddressResponse(
            address.street(),
            address.number(),
            address.complement(),
            address.district(),
            address.city(),
            address.state(),
            address.zipCode()
        );
    }
}
