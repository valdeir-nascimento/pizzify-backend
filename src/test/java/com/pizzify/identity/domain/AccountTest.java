package com.pizzify.identity.domain;

import com.pizzify.identity.domain.aggregate.Account;
import com.pizzify.identity.domain.aggregate.AccountId;
import com.pizzify.identity.domain.enums.AccountStatus;
import com.pizzify.identity.domain.enums.IdentityErrorCodes;
import com.pizzify.identity.domain.enums.Role;
import com.pizzify.identity.domain.valueobject.LoginIdentifier;
import com.pizzify.identity.domain.valueobject.PasswordCredential;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static com.pizzify.identity.support.AccountTestDataBuilder.SAMPLE_HASH;
import static com.pizzify.identity.support.AccountTestDataBuilder.anActiveCustomer;
import static com.pizzify.identity.support.AccountTestDataBuilder.anInactiveCustomer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Account aggregate")
class AccountTest {

    private static LoginIdentifier login() {
        return LoginIdentifier.of("person@pizzify.com");
    }

    private static PasswordCredential credential() {
        return PasswordCredential.of(SAMPLE_HASH);
    }

    @Test
    @DisplayName("register -> exactly {CUSTOMER}, ACTIVE, timestamps stamped")
    void givenLoginAndCredential_whenRegistering_thenActiveCustomer() {
        Account account = Account.register(AccountId.newId(), login(), credential());

        assertThat(account.getRoles()).containsExactly(Role.CUSTOMER);
        assertThat(account.getStatus()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(account.canAuthenticate()).isTrue();
        assertThat(account.getCreatedAt()).isNotNull();
        assertThat(account.getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("provision -> the given roles, ACTIVE")
    void givenRoles_whenProvisioning_thenActiveWithRoles() {
        Account account = Account.provision(AccountId.newId(), login(), credential(),
            EnumSet.of(Role.MANAGER, Role.ATTENDANT));

        assertThat(account.getRoles()).containsExactlyInAnyOrder(Role.MANAGER, Role.ATTENDANT);
        assertThat(account.getStatus()).isEqualTo(AccountStatus.ACTIVE);
    }

    @Test
    @DisplayName("provision without roles -> refusal identity.role.required")
    void givenNoRoles_whenProvisioning_thenRoleRequired() {
        assertThatThrownBy(() -> Account.provision(AccountId.newId(), login(), credential(), Set.of()))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(IdentityErrorCodes.ROLE_REQUIRED));
    }

    @Test
    @DisplayName("provision with null roles -> refusal identity.role.required")
    void givenNullRoles_whenProvisioning_thenRoleRequired() {
        assertThatThrownBy(() -> Account.provision(AccountId.newId(), login(), credential(), null))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(IdentityErrorCodes.ROLE_REQUIRED));
    }

    @Test
    @DisplayName("provision deduplicates repeated roles")
    void givenDuplicateRoles_whenProvisioning_thenStoredOnce() {
        Account account = Account.provision(AccountId.newId(), login(), credential(),
            EnumSet.of(Role.KITCHEN));

        assertThat(account.getRoles()).containsExactly(Role.KITCHEN);
    }

    @Test
    @DisplayName("reconstitute rehydrates the stored state")
    void givenStoredState_whenReconstituting_thenSameState() {
        Account account = anInactiveCustomer().withLoginIdentifier("back@pizzify.com").build();

        assertThat(account.getStatus()).isEqualTo(AccountStatus.INACTIVE);
        assertThat(account.getLoginIdentifier().value()).isEqualTo("back@pizzify.com");
        assertThat(account.getRoles()).containsExactly(Role.CUSTOMER);
    }

    @Test
    @DisplayName("getRoles returns a defensive copy (cannot be mutated from outside)")
    void givenAccount_whenMutatingReturnedRoles_thenAggregateUnchanged() {
        Account account = anActiveCustomer().build();

        assertThatThrownBy(() -> account.getRoles().add(Role.ADMIN))
            .isInstanceOf(UnsupportedOperationException.class);
        assertThat(account.getRoles()).containsExactly(Role.CUSTOMER);
    }

    @Test
    @DisplayName("never exposes the raw password; the credential masks its value")
    void givenAccount_whenInspectingCredential_thenNoPlaintextLeaks() {
        Account account = anActiveCustomer().build();

        assertThat(account.getCredential().toString()).doesNotContain(SAMPLE_HASH);
        assertThat(account.getCredential().toString()).isEqualTo("PasswordCredential[PROTECTED]");
    }

    // ----- status transitions (US4) -------------------------------------------------------------

    @Test
    @DisplayName("deactivate ACTIVE -> INACTIVE and canAuthenticate becomes false")
    void givenActive_whenDeactivating_thenInactive() {
        Account account = anActiveCustomer().build();

        account.deactivate();

        assertThat(account.getStatus()).isEqualTo(AccountStatus.INACTIVE);
        assertThat(account.canAuthenticate()).isFalse();
    }

    @Test
    @DisplayName("reactivate INACTIVE -> ACTIVE")
    void givenInactive_whenReactivating_thenActive() {
        Account account = anInactiveCustomer().build();

        account.reactivate();

        assertThat(account.getStatus()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(account.canAuthenticate()).isTrue();
    }

    @Test
    @DisplayName("deactivating an already inactive account -> invalid transition")
    void givenInactive_whenDeactivating_thenInvalidTransition() {
        Account account = anInactiveCustomer().build();

        assertThatThrownBy(account::deactivate)
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(IdentityErrorCodes.ACCOUNT_STATUS_INVALID_TRANSITION));
    }

    @Test
    @DisplayName("reactivating an already active account -> invalid transition")
    void givenActive_whenReactivating_thenInvalidTransition() {
        Account account = anActiveCustomer().build();

        assertThatThrownBy(account::reactivate)
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(IdentityErrorCodes.ACCOUNT_STATUS_INVALID_TRANSITION));
    }
}
