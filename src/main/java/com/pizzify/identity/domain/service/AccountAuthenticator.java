package com.pizzify.identity.domain.service;

import com.pizzify.identity.domain.aggregate.Account;
import com.pizzify.identity.domain.enums.IdentityErrorCodes;
import com.pizzify.identity.domain.gateway.PasswordHasher;
import com.pizzify.identity.domain.valueobject.AuthenticatedPrincipal;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.Optional;

/**
 * Autentica uma conta e protege contra enumeração de usuários: identificador inexistente, senha incorreta
 * e conta inativa produzem a <b>mesma</b> recusa genérica {@code identity.credentials.invalid} (FR-008/
 * FR-009). Quando a conta não existe, ainda executa um hash de custo equivalente para não vazar a
 * existência por tempo de resposta (anti-timing).
 */
public class AccountAuthenticator {

    /**
     * @throws DomainException genérico ({@code identity.credentials.invalid}) quando a conta não existe, a
     *                         senha não confere ou a conta está inativa.
     */
    public AuthenticatedPrincipal authenticate(final Optional<Account> maybeAccount, final String rawPassword, final PasswordHasher hasher) {
        if (maybeAccount.isEmpty()) {
            hasher.hash(rawPassword == null ? "" : rawPassword);
            throw invalidCredentials();
        }
        final Account account = maybeAccount.get();
        final boolean passwordMatches = rawPassword != null && hasher.matches(rawPassword, account.getCredential().hash());
        if (!passwordMatches || !account.canAuthenticate()) {
            throw invalidCredentials();
        }
        return AuthenticatedPrincipal.of(
            account.getId().getValue(),
            account.getLoginIdentifier().value(),
            account.getRoles());
    }

    private DomainException invalidCredentials() {
        return DomainException.with(ErrorMessage.of(
            IdentityErrorCodes.CREDENTIALS_INVALID, "Credenciais inválidas."));
    }
}
