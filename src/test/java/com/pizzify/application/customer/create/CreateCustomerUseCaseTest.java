package com.pizzify.application.customer.create;

import com.pizzify.customer.application.common.AddressInput;
import com.pizzify.customer.application.create.CreateCustomerCommand;
import com.pizzify.customer.application.create.CreateCustomerUseCaseImpl;
import com.pizzify.customer.domain.enums.CustomerErrorCodes;
import com.pizzify.customer.domain.gateway.CustomerPersistenceGateway;
import com.pizzify.customer.domain.gateway.CustomerUniquenessGateway;
import com.pizzify.customer.domain.service.CustomerUniquenessService;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CreateCustomerUseCase")
class CreateCustomerUseCaseTest {

    @Mock
    CustomerPersistenceGateway persistence;

    @Mock
    CustomerUniquenessGateway uniqueness;

    private CreateCustomerCommand validCommand() {
        return new CreateCustomerCommand("Maria Silva", "maria@exemplo.com", "+55 11 98888-7777",
                List.of(new AddressInput("Rua das Flores", "123", null, "Centro", "São Paulo", "SP", "01001-000")));
    }

    @Test
    @DisplayName("Persists and returns the customer when data is valid and email is free")
    void givenValidCommand_whenCreating_thenPersistAndReturnSuccess() {
        // given
        CreateCustomerUseCaseImpl useCase = new CreateCustomerUseCaseImpl(persistence, new CustomerUniquenessService(uniqueness));
        when(uniqueness.existsActiveByEmail(any())).thenReturn(false);

        // when
        Result<?> result = useCase.execute(validCommand());

        // then
        assertThat(result.isSuccess()).isTrue();
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Rejects an email already used by an active customer without saving")
    void givenAlreadyRegisteredEmail_whenCreating_thenReturnConflictAndDoNotSave() {
        // given
        CreateCustomerUseCaseImpl useCase = new CreateCustomerUseCaseImpl(persistence, new CustomerUniquenessService(uniqueness));
        when(uniqueness.existsActiveByEmail(any())).thenReturn(true);

        // when
        Result<?> result = useCase.execute(validCommand());

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().code()).isEqualTo(CustomerErrorCodes.EMAIL_DUPLICATED.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Accumulates all validation errors without querying or saving")
    void givenMultipleInvalidFields_whenCreating_thenAccumulateErrorsAndDoNotSave() {
        // given
        CreateCustomerUseCaseImpl useCase = new CreateCustomerUseCaseImpl(persistence, new CustomerUniquenessService(uniqueness));
        CreateCustomerCommand invalid = new CreateCustomerCommand("", "invalido", "x", List.of());

        // when
        Result<?> result = useCase.execute(invalid);

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().details()).hasSizeGreaterThanOrEqualTo(4);
        verify(uniqueness, never()).existsActiveByEmail(any());
        verify(persistence, never()).save(any());
    }
}
