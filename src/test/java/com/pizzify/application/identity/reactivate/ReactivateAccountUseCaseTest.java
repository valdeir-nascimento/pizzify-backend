package com.pizzify.application.identity.reactivate;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.identity.application.reactivate.ReactivateAccountCommand;
import com.pizzify.identity.application.reactivate.ReactivateAccountUseCaseImpl;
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
@DisplayName("ReactivateAccountUseCase")
class ReactivateAccountUseCaseTest {

    @Mock
    AccountPersistenceGateway persistence;

    ReactivateAccountUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new ReactivateAccountUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("inactive account -> ACTIVE and saved")
    void givenInactive_whenReactivating_thenActiveSaved() {
        when(persistence.findById(any())).thenReturn(Optional.of(anInactiveCustomer().build()));

        Result<AccountResponse> result = useCase.execute(new ReactivateAccountCommand(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo("ACTIVE");
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("missing -> 404")
    void givenMissing_whenReactivating_thenNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<AccountResponse> result = useCase.execute(new ReactivateAccountCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(IdentityErrorCodes.ACCOUNT_NOT_FOUND.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("already active -> 422 invalid transition (nothing saved)")
    void givenActive_whenReactivating_thenValidation() {
        when(persistence.findById(any())).thenReturn(Optional.of(anActiveCustomer().build()));

        Result<AccountResponse> result = useCase.execute(new ReactivateAccountCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        verify(persistence, never()).save(any());
    }
}
