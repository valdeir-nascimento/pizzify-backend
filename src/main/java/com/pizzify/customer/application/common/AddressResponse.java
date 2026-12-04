package com.pizzify.customer.application.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.pizzify.customer.domain.aggregate.DeliveryAddress;

import java.util.UUID;

/**
 * Projeção de um {@link DeliveryAddress} para a camada REST, incluindo o identificador próprio e a
 * indicação de endereço padrão.
 */
public record AddressResponse(
    UUID id,
    String street,
    String number,
    String complement,
    String district,
    String city,
    String state,
    String zipCode,
    @JsonProperty("default") boolean isDefault) {

    public static AddressResponse from(final DeliveryAddress address) {
        return new AddressResponse(
            address.getId().getValue(),
            address.getStreet(),
            address.getNumber(),
            address.getComplement(),
            address.getDistrict(),
            address.getCity(),
            address.getState(),
            address.getZipCode(),
            address.isDefault());
    }
}
