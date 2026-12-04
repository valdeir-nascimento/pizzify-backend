package com.pizzify.customer.domain.valueobject;

import java.util.Locale;

/**
 * Dados de endereço associados a um CEP, já traduzidos para o formato do Pizzify. Retrato
 * somente-leitura vindo da fonte externa (ViaCEP), sem número nem complemento de entrega (ambos
 * manuais — FR-008). Pode ter logradouro/bairro vazios em CEP geral de cidade.
 */
public record CepAddress(
    String zipCode,
    String street,
    String district,
    String city,
    String state
) {

    public static CepAddress of(
        final String zipCode,
        final String street,
        final String district,
        final String city,
        final String state
    ) {
        return new CepAddress(
            digitsOrNull(zipCode),
            blankToNull(street),
            blankToNull(district),
            blankToNull(city),
            upperOrNull(state));
    }

    private static String digitsOrNull(final String value) {
        if (value == null) {
            return null;
        }
        final String digits = value.replaceAll("\\D", "");
        return digits.isBlank() ? null : digits;
    }

    private static String blankToNull(final String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static String upperOrNull(final String value) {
        return value == null || value.isBlank() ? null : value.trim().toUpperCase(Locale.ROOT);
    }
}
