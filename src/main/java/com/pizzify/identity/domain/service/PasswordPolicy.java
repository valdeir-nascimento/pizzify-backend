package com.pizzify.identity.domain.service;

import com.pizzify.identity.domain.enums.IdentityErrorCodes;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

/**
 * Política mínima de senha (regra de negócio no domínio): não-branca e comprimento mínimo. Opera sobre a
 * senha <b>em claro</b>, antes do hash. Regras avançadas (complexidade, histórico, expiração) ficam fora
 * de escopo nesta feature.
 */
public class PasswordPolicy {

    private static final int MIN_LENGTH = 8;

    /**
     * @throws DomainException quando a senha é branca ({@code identity.password.required}) ou curta
     *                         ({@code identity.password.weak}).
     */
    public void validate(final String raw) {
        if (raw == null || raw.isBlank()) {
            throw DomainException.with(ErrorMessage.of(
                IdentityErrorCodes.PASSWORD_REQUIRED, "A senha é obrigatória.", "password"));
        }
        if (raw.length() < MIN_LENGTH) {
            throw DomainException.with(ErrorMessage.of(
                IdentityErrorCodes.PASSWORD_WEAK,
                "A senha deve ter ao menos " + MIN_LENGTH + " caracteres.", "password"));
        }
    }
}
