package com.pizzify.identity.application.register;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.identity.application.common.IdentityRefusals;
import com.pizzify.identity.domain.aggregate.Account;
import com.pizzify.identity.domain.aggregate.AccountId;
import com.pizzify.identity.domain.gateway.AccountPersistenceGateway;
import com.pizzify.identity.domain.gateway.PasswordHasher;
import com.pizzify.identity.domain.service.LoginIdentifierUniquenessService;
import com.pizzify.identity.domain.service.PasswordPolicy;
import com.pizzify.identity.domain.valueobject.LoginIdentifier;
import com.pizzify.identity.domain.valueobject.PasswordCredential;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Auto-registro de cliente: valida o identificador e a política de senha, garante unicidade, calcula o
 * hash e cria uma conta {@code CUSTOMER} ativa. A duplicidade (409) é checada <b>após</b> as validações
 * (422) e isolada, para não se misturarem. Sem {@code try/catch} de fluxo — as recusas do domínio são
 * absorvidas pelo {@link Notification} e traduzidas por {@link IdentityRefusals}.
 */
@Service
@RequiredArgsConstructor
public class RegisterCustomerAccountUseCaseImpl implements RegisterCustomerAccountUseCase {

    private final AccountPersistenceGateway persistence;
    private final PasswordHasher passwordHasher;
    private final PasswordPolicy passwordPolicy;
    private final LoginIdentifierUniquenessService uniqueness;

    @Override
    @Transactional
    public Result<AccountResponse> execute(final RegisterCustomerAccountCommand command) {
        final Notification notification = Notification.create();
        final LoginIdentifier login = notification.validate(() -> LoginIdentifier.of(command.loginIdentifier()));
        notification.validate(() -> {
            passwordPolicy.validate(command.password());
            return null;
        });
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
        final Account account = Account.register(AccountId.newId(), login, credential);
        persistence.save(account);
        return Result.success(AccountResponse.from(account));
    }
}
