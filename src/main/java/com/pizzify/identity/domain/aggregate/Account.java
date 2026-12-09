package com.pizzify.identity.domain.aggregate;

import com.pizzify.identity.domain.enums.AccountStatus;
import com.pizzify.identity.domain.enums.IdentityErrorCodes;
import com.pizzify.identity.domain.enums.Role;
import com.pizzify.identity.domain.validator.AccountValidator;
import com.pizzify.identity.domain.valueobject.LoginIdentifier;
import com.pizzify.identity.domain.valueobject.PasswordCredential;
import com.pizzify.shared.domain.common.AggregateRoot;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.exception.NotificationException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.handler.Notification;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Conta de acesso: credenciais + papéis + status. Fonte da verdade do <b>acesso</b> (não do perfil do
 * cliente, que é do contexto {@code customer}). A senha é guardada apenas como hash ({@link PasswordCredential}),
 * nunca em claro. Nasce válida por factory: {@code register} (auto-registro de cliente → {@code CUSTOMER}) ou
 * {@code provision} (equipe/admin → papéis informados). O ciclo de status {@code ACTIVE ⇄ INACTIVE} é
 * controlado por {@code deactivate()}/{@code reactivate()}. É <b>independente</b>: não conhece nenhum outro
 * contexto.
 */
public final class Account extends AggregateRoot<AccountId> {

    private final LoginIdentifier loginIdentifier;
    private PasswordCredential credential;
    private final Set<Role> roles;
    private AccountStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    Account(
        final AccountId id,
        final LoginIdentifier loginIdentifier,
        final PasswordCredential credential,
        final Set<Role> roles,
        final AccountStatus status,
        final Instant createdAt,
        final Instant updatedAt
    ) {
        super(id);
        this.loginIdentifier = loginIdentifier;
        this.credential = credential;
        this.roles = (roles == null || roles.isEmpty()) ? EnumSet.noneOf(Role.class) : EnumSet.copyOf(roles);
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Auto-registro de cliente: conta {@code ACTIVE} com <b>exatamente</b> o papel {@code CUSTOMER} (sem
     * elevação de privilégio). Valida acumulando num {@link Notification}.
     *
     * @throws DomainException quando a conta é inválida.
     */
    public static Account register(final AccountId id, final LoginIdentifier login, final PasswordCredential credential) {
        return create(id, login, credential, EnumSet.of(Role.CUSTOMER));
    }

    /**
     * Provisionamento de equipe/admin: conta {@code ACTIVE} com os papéis informados (≥ 1).
     *
     * @throws DomainException quando a conta é inválida (sem papel, etc.).
     */
    public static Account provision(final AccountId id, final LoginIdentifier login, final PasswordCredential credential, final Set<Role> roles) {
        return create(id, login, credential, roles);
    }

    private static Account create(final AccountId id, final LoginIdentifier login, final PasswordCredential credential, final Set<Role> roles) {
        final Instant now = Instant.now();
        final Account account = Account.builder()
            .id(id)
            .loginIdentifier(login)
            .credential(credential)
            .roles(roles)
            .status(AccountStatus.ACTIVE)
            .createdAt(now)
            .updatedAt(now)
            .build();
        final Notification notification = Notification.create();
        account.validate(notification);
        if (notification.hasErrors()) {
            throw NotificationException.with(notification.getErrors());
        }
        return account;
    }

    /**
     * Ponto único de montagem do agregado. O {@link #build()} reconstitui sem validar nem recalcular
     * (confia nos dados); as fábricas de negócio ({@link #register}/{@link #provision}) montam por aqui e
     * então validam.
     */
    public static AccountBuilder builder() {
        return new AccountBuilder();
    }

    /**
     * Desativa a conta: {@code ACTIVE → INACTIVE}.
     *
     * @throws DomainException quando a conta já está {@code INACTIVE} ({@code identity.account.status.invalidTransition}).
     */
    public void deactivate() {
        if (status != AccountStatus.ACTIVE) {
            throw DomainException.with(ErrorMessage.of(
                IdentityErrorCodes.ACCOUNT_STATUS_INVALID_TRANSITION, "A conta já está inativa."));
        }
        this.status = AccountStatus.INACTIVE;
        this.updatedAt = Instant.now();
    }

    /**
     * Reativa a conta: {@code INACTIVE → ACTIVE}.
     *
     * @throws DomainException quando a conta já está {@code ACTIVE} ({@code identity.account.status.invalidTransition}).
     */
    public void reactivate() {
        if (status != AccountStatus.INACTIVE) {
            throw DomainException.with(ErrorMessage.of(
                IdentityErrorCodes.ACCOUNT_STATUS_INVALID_TRANSITION, "A conta já está ativa."));
        }
        this.status = AccountStatus.ACTIVE;
        this.updatedAt = Instant.now();
    }

    /**
     * Só uma conta {@code ACTIVE} pode autenticar.
     */
    public boolean canAuthenticate() {
        return status.isActive();
    }

    @Override
    public void validate(final ValidationHandler handler) {
        new AccountValidator(this, handler).validate();
    }

    public LoginIdentifier getLoginIdentifier() {
        return loginIdentifier;
    }

    public PasswordCredential getCredential() {
        return credential;
    }

    public Set<Role> getRoles() {
        return Set.copyOf(roles);
    }

    public AccountStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public boolean equals(final Object o) {
        return super.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}
