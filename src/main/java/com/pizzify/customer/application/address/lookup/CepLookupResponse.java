package com.pizzify.customer.application.address.lookup;

import com.pizzify.customer.domain.valueobject.CepAddress;

/**
 * Projeção da consulta de CEP para a camada REST. Sugestão para pré-preenchimento: não inclui número
 * nem complemento de entrega (manuais — FR-008).
 */
public record CepLookupResponse(
    String cep,
    String street,
    String district,
    String city,
    String state
) {

    public static CepLookupResponse from(final CepAddress address) {
        return new CepLookupResponse(
            address.zipCode(),
            address.street(),
            address.district(),
            address.city(),
            address.state());
    }
}
