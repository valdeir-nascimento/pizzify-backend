package com.pizzify.customer.domain.valueobject;

import com.pizzify.customer.domain.enums.CustomerErrorCodes;
import com.pizzify.shared.domain.common.ValueObject;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public final class Email extends ValueObject {

    private static final String FIELD = "email";
    private static final Pattern PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final String value;

    private Email(final String value) {
        this.value = value;
    }

    /**
     * Cria um e-mail válido ou recusa.
     *
     * @throws DomainException quando o e-mail falta ou sai do formato
     */
    public static Email of(final String raw) {
        if (raw == null || raw.isBlank()) {
            throw DomainException.with(ErrorMessage.of(CustomerErrorCodes.EMAIL_REQUIRED, "E-mail é obrigatório.", FIELD));
        }
        final String normalized = raw.trim().toLowerCase(Locale.ROOT);
        if (!PATTERN.matcher(normalized).matches()) {
            throw DomainException.with(ErrorMessage.of(CustomerErrorCodes.EMAIL_INVALID, "E-mail inválido.", FIELD));
        }
        return new Email(normalized);
    }

    /**
     * Reconstitui um e-mail já válido (ex.: vindo da persistência), sem validar.
     */
    public static Email ofTrusted(final String value) {
        return new Email(value == null ? null : value.toLowerCase(Locale.ROOT));
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Email other)) {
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
