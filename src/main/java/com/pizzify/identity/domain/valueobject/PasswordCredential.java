package com.pizzify.identity.domain.valueobject;

import com.pizzify.shared.domain.common.ValueObject;

import java.util.Objects;

/**
 * Credencial de senha: guarda <b>apenas o hash</b> (string opaca, já calculada pela porta
 * {@code PasswordHasher}). <b>Nunca</b> aceita nem expõe a senha em claro. VO imutável.
 */
public final class PasswordCredential extends ValueObject {

    private final String hash;

    private PasswordCredential(final String hash) {
        this.hash = hash;
    }

    /**
     * Cria a credencial a partir de um hash não-branco.
     *
     * @throws IllegalArgumentException quando o hash é nulo ou vazio.
     */
    public static PasswordCredential of(final String hash) {
        if (hash == null || hash.isBlank()) {
            throw new IllegalArgumentException("hash da senha é obrigatório");
        }
        return new PasswordCredential(hash);
    }

    public String hash() {
        return hash;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PasswordCredential other)) {
            return false;
        }
        return hash.equals(other.hash);
    }

    @Override
    public int hashCode() {
        return Objects.hash(hash);
    }

    @Override
    public String toString() {
        return "PasswordCredential[PROTECTED]";
    }
}
