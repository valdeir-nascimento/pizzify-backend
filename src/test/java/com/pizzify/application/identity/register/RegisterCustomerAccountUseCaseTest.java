package com.pizzify.application.identity.register;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.identity.application.register.RegisterCustomerAccountCommand;
import com.pizzify.identity.application.register.RegisterCustomerAccountUseCaseImpl;
import com.pizzify.identity.domain.enums.AccountStatus;
import com.pizzify.identity.domain.enums.IdentityErrorCodes;
import com.pizzify.identity.domain.enums.Role;
import com.pizzify.identity.domain.gateway.AccountPersistenceGateway;
import com.pizzify.identity.domain.gateway.PasswordHasher;
import com.pizzify.identity.domain.service.LoginIdentifierUniquenessService;
import com.pizzify.identity.domain.service.PasswordPolicy;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RegisterCustomerAccountUseCase")
class RegisterCustomerAccountUseCaseTest {

    @Mock
    AccountPersistenceGateway persistence;

    @Mock
    PasswordHasher passwordHasher;

    RegisterCustomerAccountUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new RegisterCustomerAccountUseCaseImpl(
            persistence,
            passwordHasher,
            new PasswordPolicy(),
            new LoginIdentifierUniquenessService(persistence));
    }

    @Test
    @DisplayName("success -> ACTIVE {CUSTOMER} saved with the hashed password (no plaintext, no role elevation)")
    void givenValid_whenRegistering_thenActiveCustomerHashed() {
        when(persistence.existsByLoginIdentifier(any())).thenReturn(false);
        when(passwordHasher.hash("secret123")).thenReturn("$2a$10$hashed");

        Result<AccountResponse> result = useCase.execute(
            new RegisterCustomerAccountCommand("New@Pizzify.com", "secret123"));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(AccountStatus.ACTIVE.name());
        assertThat(result.value().roles()).containsExactly(Role.CUSTOMER.name());
        assertThat(result.value().loginIdentifier()).isEqualTo("new@pizzify.com");
        verify(passwordHasher).hash("secret123");
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("weak password -> 422 (password not hashed, nothing saved)")
    void givenWeakPassword_whenRegistering_thenValidation() {
        Result<AccountResponse> result = useCase.execute(
            new RegisterCustomerAccountCommand("new@pizzify.com", "short"));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("password");
        verify(passwordHasher, never()).hash(anyString());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("duplicate login -> 409 (password not hashed, nothing saved)")
    void givenDuplicateLogin_whenRegistering_thenConflict() {
        when(persistence.existsByLoginIdentifier(any())).thenReturn(true);

        Result<AccountResponse> result = useCase.execute(
            new RegisterCustomerAccountCommand("dup@pizzify.com", "secret123"));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(IdentityErrorCodes.LOGIN_IDENTIFIER_DUPLICATE.code());
        verify(passwordHasher, never()).hash(anyString());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("malformed login -> 422")
    void givenMalformedLogin_whenRegistering_thenValidation() {
        Result<AccountResponse> result = useCase.execute(
            new RegisterCustomerAccountCommand("not-an-email", "secret123"));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("loginIdentifier");
        verify(persistence, never()).save(any());
    }
}
