package com.pizzify.identity.application.authenticate;

import com.pizzify.identity.application.common.AuthenticationResponse;
import com.pizzify.identity.application.common.IdentityRefusals;
import com.pizzify.identity.domain.aggregate.Account;
import com.pizzify.identity.domain.gateway.AccountPersistenceGateway;
import com.pizzify.identity.domain.gateway.PasswordHasher;
import com.pizzify.identity.domain.gateway.SessionTokenIssuer;
import com.pizzify.identity.domain.service.AccountAuthenticator;
import com.pizzify.identity.domain.valueobject.AuthenticatedPrincipal;
import com.pizzify.identity.domain.valueobject.LoginIdentifier;
import com.pizzify.identity.domain.valueobject.SessionToken;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Autentica (identificador + senha) e emite a credencial de sessão. Toda falha — identificador malformado
 * ou inexistente, senha incorreta e conta inativa — retorna a <b>mesma</b> recusa genérica
 * {@code UNAUTHENTICATED} (anti-enumeração, FR-008/FR-009), nunca revelando o motivo. É ação de emissão
 * (D12): não persiste estado.
 */
@Service
@RequiredArgsConstructor
public class AuthenticateUseCaseImpl implements AuthenticateUseCase {

    private final AccountPersistenceGateway persistence;
    private final AccountAuthenticator authenticator;
    private final PasswordHasher passwordHasher;
    private final SessionTokenIssuer tokenIssuer;

    @Override
    @Transactional(readOnly = true)
    public Result<AuthenticationResponse> execute(final AuthenticateCommand command) {
        final Notification loginParsing = Notification.create();
        final LoginIdentifier login = loginParsing.validate(() -> LoginIdentifier.of(command.loginIdentifier()));
        if (loginParsing.hasErrors()) {
            // Identificador malformado: trata como credencial inválida (genérico), sem vazar o motivo.
            passwordHasher.hash(command.password() == null ? "" : command.password());
            return Result.failure(IdentityRefusals.invalidCredentials());
        }

        final Optional<Account> account = persistence.findByLoginIdentifier(login);
        final Notification notification = Notification.create();
        final AuthenticatedPrincipal principal = notification.validate(() ->
            authenticator.authenticate(account, command.password(), passwordHasher));
        if (notification.hasErrors()) {
            return Result.failure(IdentityRefusals.invalidCredentials());
        }

        final SessionToken token = tokenIssuer.issue(principal);
        return Result.success(AuthenticationResponse.from(token, principal.roles()));
    }
}
