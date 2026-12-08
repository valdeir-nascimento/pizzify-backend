package com.pizzify.application.identity.provision;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.identity.application.provision.ProvisionAccountCommand;
import com.pizzify.identity.application.provision.ProvisionAccountUseCaseImpl;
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

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProvisionAccountUseCase")
class ProvisionAccountUseCaseTest {

    @Mock
    AccountPersistenceGateway persistence;

    @Mock
    PasswordHasher passwordHasher;

    ProvisionAccountUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new ProvisionAccountUseCaseImpl(
            persistence,
            passwordHasher,
            new PasswordPolicy(),
            new LoginIdentifierUniquenessService(persistence));
    }

    @Test
    @DisplayName("success with valid roles -> ACTIVE with those roles")
    void givenValidRoles_whenProvisioning_thenActiveWithRoles() {
        when(persistence.existsByLoginIdentifier(any())).thenReturn(false);
        when(passwordHasher.hash("secret123")).thenReturn("$2a$10$hashed");

        Result<AccountResponse> result = useCase.execute(
            new ProvisionAccountCommand("boss@pizzify.com", "secret123", List.of("MANAGER", "ATTENDANT")));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(AccountStatus.ACTIVE.name());
        assertThat(result.value().roles()).containsExactlyInAnyOrder(Role.MANAGER.name(), Role.ATTENDANT.name());
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("no role -> 422 identity.role.required")
    void givenNoRole_whenProvisioning_thenRoleRequired() {
        Result<AccountResponse> result = useCase.execute(
            new ProvisionAccountCommand("boss@pizzify.com", "secret123", List.of()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("roles");
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("invalid role -> 422 identity.role.invalid")
    void givenInvalidRole_whenProvisioning_thenRoleInvalid() {
        Result<AccountResponse> result = useCase.execute(
            new ProvisionAccountCommand("boss@pizzify.com", "secret123", List.of("WIZARD")));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("roles");
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("duplicate login -> 409")
    void givenDuplicate_whenProvisioning_thenConflict() {
        when(persistence.existsByLoginIdentifier(any())).thenReturn(true);

        Result<AccountResponse> result = useCase.execute(
            new ProvisionAccountCommand("dup@pizzify.com", "secret123", List.of("MANAGER")));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(IdentityErrorCodes.LOGIN_IDENTIFIER_DUPLICATE.code());
        verify(passwordHasher, never()).hash(anyString());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("weak password -> 422")
    void givenWeakPassword_whenProvisioning_thenValidation() {
        Result<AccountResponse> result = useCase.execute(
            new ProvisionAccountCommand("boss@pizzify.com", "short", List.of("MANAGER")));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("password");
        verify(persistence, never()).save(any());
    }
}
