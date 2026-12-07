package com.pizzify.order.domain.gateway.view;

import java.util.UUID;

public record AddressView(
    UUID id,
    String street,
    String number,
    String complement,
    String district,
    String city,
    String state,
    String zipCode) {
}
