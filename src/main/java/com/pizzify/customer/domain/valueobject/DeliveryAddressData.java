package com.pizzify.customer.domain.valueobject;

public record DeliveryAddressData(
    String street,
    String number,
    String complement,
    String district,
    String city,
    String state,
    String zipCode
) {
}
