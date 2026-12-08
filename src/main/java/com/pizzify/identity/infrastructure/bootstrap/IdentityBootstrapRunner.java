package com.pizzify.identity.infrastructure.bootstrap;

import com.pizzify.identity.domain.aggregate.Account;
import com.pizzify.identity.domain.aggregate.AccountId;
import com.pizzify.identity.domain.enums.Role;
import com.pizzify.identity.domain.gateway.AccountPersistenceGateway;
import com.pizzify.identity.domain.gateway.PasswordHasher;
import com.pizzify.identity.domain.valueobject.LoginIdentifier;
import com.pizzify.identity.domain.valueobject.PasswordCredential;
import com.pizzify.identity.infrastructure.config.IdentitySecurityProperties;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.EnumSet;

@Component
@RequiredArgsConstructor
public class IdentityBootstrapRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(IdentityBootstrapRunner.class);

    private final AccountPersistenceGateway persistence;
    private final PasswordHasher passwordHasher;
    private final IdentitySecurityProperties properties;

    @Override
    public void run(final ApplicationArguments args) {
        if (persistence.existsByRole(Role.ADMIN)) {
            return;
        }
        final IdentitySecurityProperties.Identity.Bootstrap.Admin admin = properties.getIdentity().getBootstrap().getAdmin();

        final LoginIdentifier login = LoginIdentifier.of(admin.getLogin());

        final PasswordCredential credential = PasswordCredential.of(passwordHasher.hash(admin.getPassword()));

        final Account account = Account.provision(AccountId.newId(), login, credential, EnumSet.of(Role.ADMIN));

        persistence.save(account);
        log.info("Administrador inicial criado (bootstrap): {}", login.value());
    }
}
