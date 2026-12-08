package com.pizzify.application.identity.deactivate;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.identity.application.deactivate.DeactivateAccountCommand;
import com.pizzify.identity.application.deactivate.DeactivateAccountUseCaseImpl;
import com.pizzify.identity.domain.enums.IdentityErrorCodes;
import com.pizzify.identity.domain.gateway.AccountPersistenceGateway;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static com.pizzify.identity.support.AccountTestDataBuilder.anActiveCustomer;
import static com.pizzify.identity.support.AccountTestDataBuilder.anInactiveCustomer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("DeactivateAccountUseCase")
class DeactivateAccountUseCaseTest {

    @Mock
    AccountPersistenceGateway persistence;

    DeactivateAccountUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new DeactivateAccountUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("active account -> INACTIVE and saved")
    void givenActive_whenDeactivating_thenInactiveSaved() {
        when(persistence.findById(any())).thenReturn(Optional.of(anActiveCustomer().build()));

        Result<AccountResponse> result = useCase.execute(new DeactivateAccountCommand(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo("INACTIVE");
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("missing -> 404")
    void givenMissing_whenDeactivating_thenNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<AccountResponse> result = useCase.execute(new DeactivateAccountCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(IdentityErrorCodes.ACCOUNT_NOT_FOUND.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("already inactive -> 422 invalid transition (nothing saved)")
    void givenInactive_whenDeactivating_thenValidation() {
        when(persistence.findById(any())).thenReturn(Optional.of(anInactiveCustomer().build()));

        Result<AccountResponse> result = useCase.execute(new DeactivateAccountCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        verify(persistence, never()).save(any());
    }
}
