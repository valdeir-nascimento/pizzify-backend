package com.pizzify.identity.support;

import com.pizzify.identity.domain.aggregate.Account;
import com.pizzify.identity.domain.aggregate.AccountId;
import com.pizzify.identity.domain.enums.AccountStatus;
import com.pizzify.identity.domain.enums.Role;
import com.pizzify.identity.domain.valueobject.LoginIdentifier;
import com.pizzify.identity.domain.valueobject.PasswordCredential;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;

/**
 * Test Data Builder do agregado {@link Account}: monta uma conta já existente (reconstituída) com
 * credencial (hash) válida e marcos coerentes, sobrescritos de forma fluente só onde o teste se importa
 * (ex.: {@code anActiveCustomer().build()}). A senha nunca aparece em claro — só o hash opaco.
 */
public final class AccountTestDataBuilder {

    /** Hash BCrypt de exemplo (opaco; os testes que validam senha usam um {@code PasswordHasher} mockado). */
    public static final String SAMPLE_HASH = "$2a$10$abcdefghijklmnopqrstuvZ0123456789ABCDEFGHIJKLMNOPqrs";

    private AccountId id = AccountId.newId();
    private LoginIdentifier loginIdentifier = LoginIdentifier.of("user@pizzify.com");
    private PasswordCredential credential = PasswordCredential.of(SAMPLE_HASH);
    private Set<Role> roles = EnumSet.of(Role.CUSTOMER);
    private AccountStatus status = AccountStatus.ACTIVE;
    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    private AccountTestDataBuilder() {
    }

    public static AccountTestDataBuilder anActiveCustomer() {
        return new AccountTestDataBuilder();
    }

    public static AccountTestDataBuilder anActiveManager() {
        return new AccountTestDataBuilder().withRoles(Role.MANAGER);
    }

    public static AccountTestDataBuilder anActiveAdmin() {
        return new AccountTestDataBuilder()
            .withLoginIdentifier("admin@pizzify.com")
            .withRoles(Role.ADMIN);
    }

    public static AccountTestDataBuilder anInactiveCustomer() {
        return new AccountTestDataBuilder().withStatus(AccountStatus.INACTIVE);
    }

    public AccountTestDataBuilder withId(final AccountId id) {
        this.id = id;
        return this;
    }

    public AccountTestDataBuilder withLoginIdentifier(final String loginIdentifier) {
        this.loginIdentifier = LoginIdentifier.of(loginIdentifier);
        return this;
    }

    public AccountTestDataBuilder withCredentialHash(final String hash) {
        this.credential = PasswordCredential.of(hash);
        return this;
    }

    public AccountTestDataBuilder withRoles(final Role... roles) {
        this.roles = EnumSet.copyOf(Set.of(roles));
        return this;
    }

    public AccountTestDataBuilder withStatus(final AccountStatus status) {
        this.status = status;
        return this;
    }

    public AccountTestDataBuilder withCreatedAt(final Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public AccountTestDataBuilder withUpdatedAt(final Instant updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public Account build() {
        return Account.builder()
            .id(id)
            .loginIdentifier(loginIdentifier)
            .credential(credential)
            .roles(roles)
            .status(status)
            .createdAt(createdAt)
            .updatedAt(updatedAt)
            .build();
    }
}
