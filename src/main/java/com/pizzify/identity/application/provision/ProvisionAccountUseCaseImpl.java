package com.pizzify.identity.application.provision;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.identity.application.common.IdentityRefusals;
import com.pizzify.identity.domain.aggregate.Account;
import com.pizzify.identity.domain.aggregate.AccountId;
import com.pizzify.identity.domain.enums.IdentityErrorCodes;
import com.pizzify.identity.domain.enums.Role;
import com.pizzify.identity.domain.gateway.AccountPersistenceGateway;
import com.pizzify.identity.domain.gateway.PasswordHasher;
import com.pizzify.identity.domain.service.LoginIdentifierUniquenessService;
import com.pizzify.identity.domain.service.PasswordPolicy;
import com.pizzify.identity.domain.valueobject.LoginIdentifier;
import com.pizzify.identity.domain.valueobject.PasswordCredential;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Provisiona uma conta de equipe/admin: valida identificador, senha e papéis (≥1, cada um válido),
 * garante unicidade, calcula o hash e cria a conta ativa com os papéis informados. Duplicidade (409)
 * isolada após as validações (422). Sem {@code try/catch} de fluxo.
 */
@Service
@RequiredArgsConstructor
public class ProvisionAccountUseCaseImpl implements ProvisionAccountUseCase {

    private final AccountPersistenceGateway persistence;
    private final PasswordHasher passwordHasher;
    private final PasswordPolicy passwordPolicy;
    private final LoginIdentifierUniquenessService uniqueness;

    @Override
    @Transactional
    public Result<AccountResponse> execute(final ProvisionAccountCommand command) {
        final Notification notification = Notification.create();
        final LoginIdentifier login = notification.validate(() -> LoginIdentifier.of(command.loginIdentifier()));
        notification.validate(() -> {
            passwordPolicy.validate(command.password());
            return null;
        });
        final Set<Role> roles = notification.validate(() -> resolveRoles(command.roles()));
        if (notification.hasErrors()) {
            return Result.failure(IdentityRefusals.from(notification));
        }

        notification.validate(() -> {
            uniqueness.requireUnique(login);
            return login;
        });
        if (notification.hasErrors()) {
            return Result.failure(IdentityRefusals.from(notification));
        }

        final PasswordCredential credential = PasswordCredential.of(passwordHasher.hash(command.password()));
        final Account account = Account.provision(AccountId.newId(), login, credential, roles);
        persistence.save(account);
        return Result.success(AccountResponse.from(account));
    }

    private Set<Role> resolveRoles(final List<String> rawRoles) {
        if (rawRoles == null || rawRoles.isEmpty()) {
            throw DomainException.with(ErrorMessage.of(
                IdentityErrorCodes.ROLE_REQUIRED, "A conta deve ter ao menos um papel.", "roles"));
        }
        final Set<Role> roles = EnumSet.noneOf(Role.class);
        for (final String raw : rawRoles) {
            roles.add(Role.from(raw));
        }
        return roles;
    }
}
