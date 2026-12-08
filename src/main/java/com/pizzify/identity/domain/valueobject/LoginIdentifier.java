package com.pizzify.identity.domain.valueobject;

import com.pizzify.identity.domain.enums.IdentityErrorCodes;
import com.pizzify.shared.domain.common.ValueObject;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Identificador de login (e-mail). Normalizado (trim + lowercase) para unicidade case-insensitive.
 * VO imutável, igualdade por valor. Recusa por {@link DomainException} (absorvida pelo {@code Notification}
 * na camada de aplicação).
 */
public final class LoginIdentifier extends ValueObject {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final String value;

    private LoginIdentifier(final String value) {
        this.value = value;
    }

    public static LoginIdentifier of(final String raw) {
        if (raw == null || raw.isBlank()) {
            throw DomainException.with(ErrorMessage.of(
                IdentityErrorCodes.LOGIN_IDENTIFIER_REQUIRED,
                "O identificador de login é obrigatório.", "loginIdentifier"));
        }
        final String normalized = raw.trim().toLowerCase();
        if (!EMAIL.matcher(normalized).matches()) {
            throw DomainException.with(ErrorMessage.of(
                IdentityErrorCodes.LOGIN_IDENTIFIER_INVALID,
                "O identificador de login deve ser um e-mail válido.", "loginIdentifier"));
        }
        return new LoginIdentifier(normalized);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LoginIdentifier other)) {
            return false;
        }
        return value.equals(other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
