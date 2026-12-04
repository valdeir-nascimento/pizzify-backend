package com.pizzify.customer.infrastructure.integration.viacep;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.pizzify.customer.domain.valueobject.CepAddress;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ViaCepResponse(
    String cep,
    String logradouro,
    String bairro,
    String localidade,
    String uf,
    String erro
) {

    boolean isError() {
        return erro != null && "true".equalsIgnoreCase(erro.trim());
    }

    boolean hasNoUsableAddress() {
        return isBlank(localidade) || isBlank(uf);
    }

    CepAddress toCepAddress() {
        return CepAddress.of(cep, logradouro, bairro, localidade, uf);
    }

    private static boolean isBlank(final String value) {
        return value == null || value.isBlank();
    }
}
