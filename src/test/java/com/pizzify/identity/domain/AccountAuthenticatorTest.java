package com.pizzify.identity.domain;

import com.pizzify.identity.domain.aggregate.Account;
import com.pizzify.identity.domain.enums.IdentityErrorCodes;
import com.pizzify.identity.domain.enums.Role;
import com.pizzify.identity.domain.gateway.PasswordHasher;
import com.pizzify.identity.domain.service.AccountAuthenticator;
import com.pizzify.identity.domain.valueobject.AuthenticatedPrincipal;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.pizzify.identity.support.AccountTestDataBuilder.SAMPLE_HASH;
import static com.pizzify.identity.support.AccountTestDataBuilder.anActiveCustomer;
import static com.pizzify.identity.support.AccountTestDataBuilder.anInactiveCustomer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AccountAuthenticator domain service (anti-enumeration)")
class AccountAuthenticatorTest {

    @Mock
    PasswordHasher hasher;

    private final AccountAuthenticator authenticator = new AccountAuthenticator();

    @Test
    @DisplayName("active account + correct password -> AuthenticatedPrincipal with id/login/roles")
    void givenActiveAndCorrect_whenAuthenticating_thenPrincipal() {
        Account account = anActiveCustomer().withLoginIdentifier("ok@pizzify.com").build();
        when(hasher.matches("secret-pass", SAMPLE_HASH)).thenReturn(true);

        AuthenticatedPrincipal principal = authenticator.authenticate(Optional.of(account), "secret-pass", hasher);

        assertThat(principal.accountId()).isEqualTo(account.getId().getValue());
        assertThat(principal.loginIdentifier()).isEqualTo("ok@pizzify.com");
        assertThat(principal.roles()).containsExactly(Role.CUSTOMER);
    }

    @Test
    @DisplayName("unknown identifier -> generic identity.credentials.invalid (and still hashes: anti-timing)")
    void givenUnknown_whenAuthenticating_thenGenericAndHashes() {
        assertThatThrownBy(() -> authenticator.authenticate(Optional.empty(), "whatever", hasher))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(IdentityErrorCodes.CREDENTIALS_INVALID));

        verify(hasher).hash(anyString());
    }

    @Test
    @DisplayName("wrong password -> generic identity.credentials.invalid")
    void givenWrongPassword_whenAuthenticating_thenGeneric() {
        Account account = anActiveCustomer().build();
        when(hasher.matches(eq("wrong"), any())).thenReturn(false);

        assertThatThrownBy(() -> authenticator.authenticate(Optional.of(account), "wrong", hasher))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(IdentityErrorCodes.CREDENTIALS_INVALID));
    }

    @Test
    @DisplayName("inactive account + correct password -> same generic identity.credentials.invalid")
    void givenInactiveButCorrect_whenAuthenticating_thenGeneric() {
        Account account = anInactiveCustomer().build();
        when(hasher.matches("secret-pass", SAMPLE_HASH)).thenReturn(true);

        assertThatThrownBy(() -> authenticator.authenticate(Optional.of(account), "secret-pass", hasher))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(IdentityErrorCodes.CREDENTIALS_INVALID));
    }
}
