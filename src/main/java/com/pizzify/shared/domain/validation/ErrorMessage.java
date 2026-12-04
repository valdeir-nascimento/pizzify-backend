package com.pizzify.shared.domain.validation;

import com.pizzify.shared.domain.ErrorCode;

/**
 * Uma violação: o código estável da regra, a mensagem em português e, quando couber, o campo recusado.
 *
 * <p>Quem reage à recusa (um teste, um log, a apresentação) distingue a regra pelo {@code code}; o
 * {@code message} é o texto que a pessoa lê e pode mudar sem aviso.
 */
public record ErrorMessage(ErrorCode code, String message, String field) {

    public static ErrorMessage of(final ErrorCode code, final String message) {
        return new ErrorMessage(code, message, null);
    }

    public static ErrorMessage of(final ErrorCode code, final String message, final String field) {
        return new ErrorMessage(code, message, field);
    }
}
