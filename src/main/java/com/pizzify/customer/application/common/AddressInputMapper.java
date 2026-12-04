package com.pizzify.customer.application.common;

import com.pizzify.customer.domain.valueobject.DeliveryAddressData;

import java.util.List;

public final class AddressInputMapper {

    private AddressInputMapper() {
    }

    public static List<DeliveryAddressData> toData(List<AddressInput> inputs) {
        if (inputs == null) {
            return List.of();
        }
        return inputs.stream()
            .map(AddressInputMapper::toData)
            .toList();
    }

    public static DeliveryAddressData toData(AddressInput input) {
        if (input == null) {
            return new DeliveryAddressData(null, null, null, null, null, null, null);
        }
        return new DeliveryAddressData(
            input.street(), input.number(), input.complement(), input.district(),
            input.city(), input.state(), input.zipCode());
    }
}
