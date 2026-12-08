package com.pizzify.identity.infrastructure.config;

import com.pizzify.identity.domain.gateway.AccountPersistenceGateway;
import com.pizzify.identity.domain.service.AccountAuthenticator;
import com.pizzify.identity.domain.service.LoginIdentifierUniquenessService;
import com.pizzify.identity.domain.service.PasswordPolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class IdentityDomainServiceConfig {

    @Bean
    public PasswordPolicy passwordPolicy() {
        return new PasswordPolicy();
    }

    @Bean
    public LoginIdentifierUniquenessService loginIdentifierUniquenessService(final AccountPersistenceGateway persistence) {
        return new LoginIdentifierUniquenessService(persistence);
    }

    @Bean
    public AccountAuthenticator accountAuthenticator() {
        return new AccountAuthenticator();
    }
}
