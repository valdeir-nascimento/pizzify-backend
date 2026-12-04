package com.pizzify.customer.domain.valueobject;

import com.pizzify.customer.domain.enums.CustomerErrorCodes;
import com.pizzify.shared.domain.common.ValueObject;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.Objects;

public final class Phone extends ValueObject {

    private static final String FIELD = "phone";

    private final String value;

    private Phone(final String value) {
        this.value = value;
    }

    /**
     * Cria um telefone válido ou recusa.
     *
     * @throws DomainException quando o telefone falta ou sai do formato
     */
    public static Phone of(final String raw) {
        if (raw == null || raw.isBlank()) {
            throw DomainException.with(ErrorMessage.of(CustomerErrorCodes.PHONE_REQUIRED, "Telefone é obrigatório.", FIELD));
        }
        final String trimmed = raw.trim();
        final int digits = trimmed.replaceAll("\\D", "").length();
        if (digits < 10 || digits > 13) {
            throw DomainException.with(ErrorMessage.of(CustomerErrorCodes.PHONE_INVALID, "Telefone inválido.", FIELD));
        }
        return new Phone(trimmed);
    }

    /**
     * Reconstitui um telefone já válido (ex.: vindo da persistência), sem validar.
     */
    public static Phone ofTrusted(final String value) {
        return new Phone(value);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Phone other)) {
            return false;
        }
        return Objects.equals(value, other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
