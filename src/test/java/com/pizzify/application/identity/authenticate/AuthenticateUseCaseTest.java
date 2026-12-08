package com.pizzify.application.identity.authenticate;

import com.pizzify.identity.application.authenticate.AuthenticateCommand;
import com.pizzify.identity.application.authenticate.AuthenticateUseCaseImpl;
import com.pizzify.identity.application.common.AuthenticationResponse;
import com.pizzify.identity.domain.enums.IdentityErrorCodes;
import com.pizzify.identity.domain.enums.Role;
import com.pizzify.identity.domain.gateway.AccountPersistenceGateway;
import com.pizzify.identity.domain.gateway.PasswordHasher;
import com.pizzify.identity.domain.gateway.SessionTokenIssuer;
import com.pizzify.identity.domain.service.AccountAuthenticator;
import com.pizzify.identity.domain.valueobject.AuthenticatedPrincipal;
import com.pizzify.identity.domain.valueobject.SessionToken;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static com.pizzify.identity.support.AccountTestDataBuilder.anActiveCustomer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthenticateUseCase")
class AuthenticateUseCaseTest {

    @Mock
    AccountPersistenceGateway persistence;

    @Mock
    AccountAuthenticator authenticator;

    @Mock
    PasswordHasher passwordHasher;

    @Mock
    SessionTokenIssuer tokenIssuer;

    AuthenticateUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new AuthenticateUseCaseImpl(persistence, authenticator, passwordHasher, tokenIssuer);
    }

    private static DomainException invalidCredentials() {
        return DomainException.with(ErrorMessage.of(IdentityErrorCodes.CREDENTIALS_INVALID, "Credenciais inválidas."));
    }

    @Test
    @DisplayName("valid credentials of an active account -> 200 with the session token and roles")
    void givenValid_whenAuthenticating_thenToken() {
        Instant now = Instant.now();
        AuthenticatedPrincipal principal = AuthenticatedPrincipal.of(
            UUID.randomUUID(), "ok@pizzify.com", Set.of(Role.CUSTOMER));
        when(persistence.findByLoginIdentifier(any())).thenReturn(Optional.of(anActiveCustomer().build()));
        when(authenticator.authenticate(any(), any(), any())).thenReturn(principal);
        when(tokenIssuer.issue(principal)).thenReturn(
            SessionToken.of("the-token", now, now.plus(1, ChronoUnit.HOURS)));

        Result<AuthenticationResponse> result = useCase.execute(
            new AuthenticateCommand("ok@pizzify.com", "secret123"));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().accessToken()).isEqualTo("the-token");
        assertThat(result.value().tokenType()).isEqualTo("Bearer");
        assertThat(result.value().roles()).containsExactly(Role.CUSTOMER.name());
    }

    @Test
    @DisplayName("invalid credentials -> 401 generic (no token issued)")
    void givenInvalid_whenAuthenticating_thenUnauthenticated() {
        when(persistence.findByLoginIdentifier(any())).thenReturn(Optional.empty());
        when(authenticator.authenticate(any(), any(), any())).thenThrow(invalidCredentials());

        Result<AuthenticationResponse> result = useCase.execute(
            new AuthenticateCommand("ghost@pizzify.com", "whatever1"));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.UNAUTHENTICATED);
        assertThat(result.error().code()).isEqualTo(IdentityErrorCodes.CREDENTIALS_INVALID.code());
        verify(tokenIssuer, never()).issue(any());
    }

    @Test
    @DisplayName("inactive account -> same 401 generic")
    void givenInactive_whenAuthenticating_thenUnauthenticated() {
        when(persistence.findByLoginIdentifier(any())).thenReturn(
            Optional.of(com.pizzify.identity.support.AccountTestDataBuilder.anInactiveCustomer().build()));
        when(authenticator.authenticate(any(), any(), any())).thenThrow(invalidCredentials());

        Result<AuthenticationResponse> result = useCase.execute(
            new AuthenticateCommand("inactive@pizzify.com", "secret123"));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.UNAUTHENTICATED);
        verify(tokenIssuer, never()).issue(any());
    }

    @Test
    @DisplayName("malformed login -> 401 generic without touching persistence (anti-timing hash still runs)")
    void givenMalformedLogin_whenAuthenticating_thenUnauthenticated() {
        Result<AuthenticationResponse> result = useCase.execute(
            new AuthenticateCommand("not-an-email", "secret123"));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.UNAUTHENTICATED);
        verify(persistence, never()).findByLoginIdentifier(any());
        verify(passwordHasher).hash(anyString());
        verify(tokenIssuer, never()).issue(any());
    }
}
