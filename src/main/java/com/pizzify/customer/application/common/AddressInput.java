package com.pizzify.customer.application.common;

public record AddressInput(
    String street,
    String number,
    String complement,
    String district,
    String city,
    String state,
    String zipCode
) {
}
