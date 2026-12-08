package com.pizzify.identity.domain.valueobject;

import java.time.Instant;
import java.util.Objects;

/**
 * Credencial de sessão emitida na autenticação: o valor verificável (token) e seus marcos de validade.
 * Opaco ao domínio quanto ao formato (JWT é detalhe de infraestrutura). Imutável.
 */
public record SessionToken(String value, Instant issuedAt, Instant expiresAt) {

    public SessionToken {
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(issuedAt, "issuedAt");
        Objects.requireNonNull(expiresAt, "expiresAt");
    }

    public static SessionToken of(final String value, final Instant issuedAt, final Instant expiresAt) {
        return new SessionToken(value, issuedAt, expiresAt);
    }
}
