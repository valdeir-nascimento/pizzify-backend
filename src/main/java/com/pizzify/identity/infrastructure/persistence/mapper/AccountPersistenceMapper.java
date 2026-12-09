package com.pizzify.identity.infrastructure.persistence.mapper;

import com.pizzify.identity.domain.aggregate.Account;
import com.pizzify.identity.domain.aggregate.AccountId;
import com.pizzify.identity.domain.valueobject.LoginIdentifier;
import com.pizzify.identity.domain.valueobject.PasswordCredential;
import com.pizzify.identity.infrastructure.persistence.entity.AccountJpaEntity;
import org.springframework.stereotype.Component;

import java.util.EnumSet;

@Component
public class AccountPersistenceMapper {

    public Account toDomain(final AccountJpaEntity entity) {
        return Account.builder()
            .id(AccountId.of(entity.getId()))
            .loginIdentifier(LoginIdentifier.of(entity.getLoginIdentifier()))
            .credential(PasswordCredential.of(entity.getPasswordHash()))
            .roles(EnumSet.copyOf(entity.getRoles()))
            .status(entity.getStatus())
            .createdAt(entity.getCreatedAt())
            .updatedAt(entity.getUpdatedAt())
            .build();
    }

    public AccountJpaEntity from(final Account account) {
        final AccountJpaEntity entity = new AccountJpaEntity();
        apply(account, entity);
        return entity;
    }

    public void apply(final Account account, final AccountJpaEntity entity) {
        entity.setId(account.getId().getValue());
        entity.setLoginIdentifier(account.getLoginIdentifier().value());
        entity.setPasswordHash(account.getCredential().hash());
        entity.setStatus(account.getStatus());
        entity.setRoles(EnumSet.copyOf(account.getRoles()));
        entity.setCreatedAt(account.getCreatedAt());
        entity.setUpdatedAt(account.getUpdatedAt());
    }
}
