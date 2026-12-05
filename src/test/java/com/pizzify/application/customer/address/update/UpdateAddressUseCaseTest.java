package com.pizzify.application.customer.address.update;

import com.pizzify.customer.application.address.update.UpdateAddressCommand;
import com.pizzify.customer.application.address.update.UpdateAddressUseCaseImpl;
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
@DisplayName("UpdateAddressUseCase")
class UpdateAddressUseCaseTest {

    @Mock
    CustomerPersistenceGateway persistence;

    private Customer activeCustomer() {
        return Customer.create("Maria Silva", "maria@exemplo.com", "+55 11 98888-7777",
                List.of(new DeliveryAddressData("Rua das Flores", "123", null, "Centro", "São Paulo", "SP", "01001-000")));
    }

    private AddressInput validInput() {
        return new AddressInput("Rua Editada", "999", "Apto 1", "Centro", "São Paulo", "SP", "01001-000");
    }

    @Test
    @DisplayName("Updates the address preserving its id and persists the customer")
    void givenExistingAddress_whenUpdating_thenPersistAndKeepId() {
        // given
        UpdateAddressUseCaseImpl useCase = new UpdateAddressUseCaseImpl(persistence);
        Customer customer = activeCustomer();
        UUID addressId = customer.getAddresses().getFirst().getId().getValue();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));

        // when
        Result<?> result = useCase.execute(new UpdateAddressCommand(customer.getId().getValue(), addressId, validInput()));

        // then
        assertThat(result.isSuccess()).isTrue();
        assertThat(customer.getAddresses().getFirst().getId().getValue()).isEqualTo(addressId);
        assertThat(customer.getAddresses().getFirst().getStreet()).isEqualTo("Rua Editada");
        verify(persistence).save(customer);
    }

    @Test
    @DisplayName("Returns not-found when the customer does not exist")
    void givenUnknownCustomer_whenUpdating_thenReturnCustomerNotFound() {
        // given
        UpdateAddressUseCaseImpl useCase = new UpdateAddressUseCaseImpl(persistence);
        when(persistence.findById(any())).thenReturn(Optional.empty());

        // when
        Result<?> result = useCase.execute(new UpdateAddressCommand(UUID.randomUUID(), UUID.randomUUID(), validInput()));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().code()).isEqualTo(CustomerErrorCodes.NOT_FOUND.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Returns address-not-found when the address does not belong to the customer")
    void givenUnknownAddress_whenUpdating_thenReturnAddressNotFound() {
        // given
        UpdateAddressUseCaseImpl useCase = new UpdateAddressUseCaseImpl(persistence);
        Customer customer = activeCustomer();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));

        // when
        Result<?> result = useCase.execute(new UpdateAddressCommand(customer.getId().getValue(), UUID.randomUUID(), validInput()));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().code()).isEqualTo(CustomerErrorCodes.ADDRESS_NOT_FOUND.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects updating an address of an inactive customer with a conflict")
    void givenInactiveCustomer_whenUpdating_thenReturnConflict() {
        // given
        UpdateAddressUseCaseImpl useCase = new UpdateAddressUseCaseImpl(persistence);
        Customer customer = activeCustomer();
        UUID addressId = customer.getAddresses().getFirst().getId().getValue();
        customer.deactivate();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));

        // when
        Result<?> result = useCase.execute(new UpdateAddressCommand(customer.getId().getValue(), addressId, validInput()));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().code()).isEqualTo(CustomerErrorCodes.INACTIVE.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Accumulates validation errors without saving when the new data is invalid")
    void givenInvalidData_whenUpdating_thenReturnFailureAndDoNotSave() {
        // given
        UpdateAddressUseCaseImpl useCase = new UpdateAddressUseCaseImpl(persistence);
        Customer customer = activeCustomer();
        UUID addressId = customer.getAddresses().getFirst().getId().getValue();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));
        AddressInput invalid = new AddressInput("", "", null, "", "", "SPX", "");

        // when
        Result<?> result = useCase.execute(new UpdateAddressCommand(customer.getId().getValue(), addressId, invalid));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().details()).isNotEmpty();
        verify(persistence, never()).save(any());
    }
}
