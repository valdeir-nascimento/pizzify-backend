package com.pizzify.application.identity.get;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.identity.application.get.GetAccountByIdQuery;
import com.pizzify.identity.application.get.GetAccountByIdUseCaseImpl;
import com.pizzify.identity.domain.enums.IdentityErrorCodes;
import com.pizzify.identity.domain.enums.Role;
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

import static com.pizzify.identity.support.AccountTestDataBuilder.anActiveManager;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetAccountByIdUseCase")
class GetAccountByIdUseCaseTest {

    @Mock
    AccountPersistenceGateway persistence;

    GetAccountByIdUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetAccountByIdUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("found -> AccountResponse (roles/status, never a password)")
    void givenExisting_whenGetting_thenResponse() {
        when(persistence.findById(any())).thenReturn(
            Optional.of(anActiveManager().withLoginIdentifier("boss@pizzify.com").build()));

        Result<AccountResponse> result = useCase.execute(new GetAccountByIdQuery(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().loginIdentifier()).isEqualTo("boss@pizzify.com");
        assertThat(result.value().roles()).containsExactly(Role.MANAGER.name());
        assertThat(result.value().status()).isEqualTo("ACTIVE");
    }

    @Test
    @DisplayName("missing -> 404 identity.account.notFound")
    void givenMissing_whenGetting_thenNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<AccountResponse> result = useCase.execute(new GetAccountByIdQuery(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(IdentityErrorCodes.ACCOUNT_NOT_FOUND.code());
    }
}
