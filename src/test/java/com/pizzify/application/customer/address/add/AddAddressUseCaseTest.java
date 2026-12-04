package com.pizzify.application.customer.address.add;

import com.pizzify.customer.application.address.add.AddAddressCommand;
import com.pizzify.customer.application.address.add.AddAddressUseCaseImpl;
import com.pizzify.customer.application.common.AddressInput;
import com.pizzify.customer.domain.aggregate.Customer;
import com.pizzify.customer.domain.enums.CustomerErrorCodes;
import com.pizzify.customer.domain.gateway.CustomerPersistenceGateway;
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
@DisplayName("AddAddressUseCase")
class AddAddressUseCaseTest {

    @Mock
    CustomerPersistenceGateway persistence;

    private Customer activeCustomer() {
        return Customer.create("Maria Silva", "maria@exemplo.com", "+55 11 98888-7777",
                List.of(new DeliveryAddressData("Rua das Flores", "123", null, "Centro", "São Paulo", "SP", "01001-000")));
    }

    private AddressInput validInput() {
        return new AddressInput("Rua Nova", "456", null, "Bairro", "São Paulo", "SP", "02002-000");
    }

    @Test
    @DisplayName("Adds the address and persists the customer when data is valid")
    void givenActiveCustomer_whenAddingValidAddress_thenPersistAndReturnSuccess() {
        // given
        AddAddressUseCaseImpl useCase = new AddAddressUseCaseImpl(persistence);
        Customer customer = activeCustomer();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));

        // when
        Result<?> result = useCase.execute(new AddAddressCommand(customer.getId().getValue(), validInput()));

        // then
        assertThat(result.isSuccess()).isTrue();
        assertThat(customer.getAddresses()).hasSize(2);
        verify(persistence).save(customer);
    }

    @Test
    @DisplayName("Returns not-found and does not save when the customer does not exist")
    void givenUnknownCustomer_whenAddingAddress_thenReturnNotFoundAndDoNotSave() {
        // given
        AddAddressUseCaseImpl useCase = new AddAddressUseCaseImpl(persistence);
        when(persistence.findById(any())).thenReturn(Optional.empty());

        // when
        Result<?> result = useCase.execute(new AddAddressCommand(UUID.randomUUID(), validInput()));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().code()).isEqualTo(CustomerErrorCodes.NOT_FOUND.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects adding an address to an inactive customer with a conflict")
    void givenInactiveCustomer_whenAddingAddress_thenReturnConflictAndDoNotSave() {
        // given
        AddAddressUseCaseImpl useCase = new AddAddressUseCaseImpl(persistence);
        Customer customer = activeCustomer();
        customer.deactivate();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));

        // when
        Result<?> result = useCase.execute(new AddAddressCommand(customer.getId().getValue(), validInput()));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().code()).isEqualTo(CustomerErrorCodes.INACTIVE.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Accumulates validation errors without saving when the address is invalid")
    void givenInvalidAddress_whenAdding_thenReturnFailureAndDoNotSave() {
        // given
        AddAddressUseCaseImpl useCase = new AddAddressUseCaseImpl(persistence);
        Customer customer = activeCustomer();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));
        AddressInput invalid = new AddressInput("", "", null, "", "", "SPX", "");

        // when
        Result<?> result = useCase.execute(new AddAddressCommand(customer.getId().getValue(), invalid));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().details()).isNotEmpty();
        verify(persistence, never()).save(any());
    }
}
