package com.pizzify.identity.domain.aggregate;

import com.pizzify.identity.domain.enums.AccountStatus;
import com.pizzify.identity.domain.enums.Role;
import com.pizzify.identity.domain.valueobject.LoginIdentifier;
import com.pizzify.identity.domain.valueobject.PasswordCredential;

import java.time.Instant;
import java.util.Set;

public final class AccountBuilder {

    private AccountId id;
    private LoginIdentifier loginIdentifier;
    private PasswordCredential credential;
    private Set<Role> roles;
    private AccountStatus status;
    private Instant createdAt;
    private Instant updatedAt;

    AccountBuilder() {
    }

    public AccountBuilder id(final AccountId id) {
        this.id = id;
        return this;
    }

    public AccountBuilder loginIdentifier(final LoginIdentifier loginIdentifier) {
        this.loginIdentifier = loginIdentifier;
        return this;
    }

    public AccountBuilder credential(final PasswordCredential credential) {
        this.credential = credential;
        return this;
    }

    public AccountBuilder roles(final Set<Role> roles) {
        this.roles = roles;
        return this;
    }

    public AccountBuilder status(final AccountStatus status) {
        this.status = status;
        return this;
    }

    public AccountBuilder createdAt(final Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public AccountBuilder updatedAt(final Instant updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public Account build() {
        return new Account(
            id,
            loginIdentifier,
            credential,
            roles,
            status,
            createdAt,
            updatedAt
        );
    }
}
