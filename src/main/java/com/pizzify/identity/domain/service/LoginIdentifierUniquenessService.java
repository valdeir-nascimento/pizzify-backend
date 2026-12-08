package com.pizzify.identity.domain.service;

import com.pizzify.identity.domain.enums.IdentityErrorCodes;
import com.pizzify.identity.domain.gateway.AccountPersistenceGateway;
import com.pizzify.identity.domain.valueobject.LoginIdentifier;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

/**
 * Garante a invariante "identificador de login único" na criação: recusa quando já existe conta com o
 * mesmo identificador. Rede de segurança adicional é o índice único {@code ux_identity_account_login}.
 */
public class LoginIdentifierUniquenessService {

    private final AccountPersistenceGateway persistence;

    public LoginIdentifierUniquenessService(final AccountPersistenceGateway persistence) {
        this.persistence = persistence;
    }

    /**
     * @throws DomainException quando o identificador já está em uso ({@code identity.loginIdentifier.duplicate}).
     */
    public void requireUnique(final LoginIdentifier loginIdentifier) {
        if (persistence.existsByLoginIdentifier(loginIdentifier)) {
            throw DomainException.with(ErrorMessage.of(
                IdentityErrorCodes.LOGIN_IDENTIFIER_DUPLICATE,
                "Já existe uma conta com este identificador de login.", "loginIdentifier"));
        }
    }
}
