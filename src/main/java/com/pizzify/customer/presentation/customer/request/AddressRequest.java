package com.pizzify.customer.presentation.customer.request;

import com.pizzify.customer.application.common.AddressInput;

import java.util.List;

public record AddressRequest(
    String street,
    String number,
    String complement,
    String district,
    String city,
    String state,
    String zipCode
) {

    public AddressInput from() {
        return new AddressInput(street, number, complement, district, city, state, zipCode);
    }

    public static List<AddressInput> from(List<AddressRequest> addresses) {
        if (addresses == null) {
            return List.of();
        }
        return addresses.stream()
            .map(AddressRequest::from)
            .toList();
    }
}
