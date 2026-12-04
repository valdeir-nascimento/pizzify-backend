package com.pizzify.application.customer.update;

import com.pizzify.customer.application.update.UpdateCustomerCommand;
import com.pizzify.customer.application.update.UpdateCustomerUseCaseImpl;
import com.pizzify.customer.domain.aggregate.Customer;
import com.pizzify.customer.domain.enums.CustomerErrorCodes;
import com.pizzify.customer.domain.gateway.CustomerPersistenceGateway;
import com.pizzify.customer.domain.gateway.CustomerUniquenessGateway;
import com.pizzify.customer.domain.service.CustomerUniquenessService;
import com.pizzify.customer.domain.valueobject.DeliveryAddressData;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UpdateCustomerUseCase")
class UpdateCustomerUseCaseTest {

    @Mock
    CustomerPersistenceGateway persistence;

    @Mock
    CustomerUniquenessGateway uniqueness;

    private Customer sampleCustomer() {
        DeliveryAddressData address = new DeliveryAddressData("Rua", "1", null, "Centro", "São Paulo", "SP", "01001-000");
        return Customer.create("Maria", "maria@exemplo.com", "+55 11 98888-7777", List.of(address));
    }

    private UpdateCustomerCommand command(UUID id, String email) {
        return new UpdateCustomerCommand(id, "Maria Souza", email, "+55 11 97777-6666");
    }

    @Test
    @DisplayName("Updates the customer when data is valid")
    void givenValidCommand_whenUpdating_thenPersistAndReturnSuccess() {
        // given
        UpdateCustomerUseCaseImpl useCase = new UpdateCustomerUseCaseImpl(persistence, new CustomerUniquenessService(uniqueness));
        Customer customer = sampleCustomer();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));
        when(uniqueness.existsActiveByEmailExcluding(any(), any())).thenReturn(false);

        // when
        Result<?> result = useCase.execute(command(customer.getId().getValue(), "souza@exemplo.com"));

        // then
        assertThat(result.isSuccess()).isTrue();
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Rejects changing the email to one owned by another active customer")
    void givenEmailOfAnotherActiveCustomer_whenUpdating_thenReturnConflictAndDoNotSave() {
        // given
        UpdateCustomerUseCaseImpl useCase = new UpdateCustomerUseCaseImpl(persistence, new CustomerUniquenessService(uniqueness));
        Customer customer = sampleCustomer();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));
        when(uniqueness.existsActiveByEmailExcluding(any(), any())).thenReturn(true);

        // when
        Result<?> result = useCase.execute(command(customer.getId().getValue(), "outro@exemplo.com"));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().code()).isEqualTo(CustomerErrorCodes.EMAIL_DUPLICATED.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Returns not-found when the customer does not exist")
    void givenUnknownCustomerId_whenUpdating_thenReturnNotFound() {
        // given
        UpdateCustomerUseCaseImpl useCase = new UpdateCustomerUseCaseImpl(persistence, new CustomerUniquenessService(uniqueness));
        when(persistence.findById(any())).thenReturn(Optional.empty());

        // when
        Result<?> result = useCase.execute(command(UUID.randomUUID(), "souza@exemplo.com"));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().code()).isEqualTo(CustomerErrorCodes.NOT_FOUND.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects invalid data without checking email uniqueness or saving")
    void givenInvalidData_whenUpdating_thenReturnFailureAndDoNotSave() {
        // given
        UpdateCustomerUseCaseImpl useCase = new UpdateCustomerUseCaseImpl(persistence, new CustomerUniquenessService(uniqueness));
        Customer customer = sampleCustomer();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));
        UpdateCustomerCommand invalid = new UpdateCustomerCommand(
                customer.getId().getValue(), "", "invalido", "x");

        // when
        Result<?> result = useCase.execute(invalid);

        // then
        assertThat(result.isFailure()).isTrue();
        verify(uniqueness, never()).existsActiveByEmailExcluding(any(), any());
        verify(persistence, never()).save(any());
    }
}
