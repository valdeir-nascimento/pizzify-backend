package com.pizzify.application.customer.address.remove;

import com.pizzify.customer.application.address.remove.RemoveAddressCommand;
import com.pizzify.customer.application.address.remove.RemoveAddressUseCaseImpl;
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
@DisplayName("RemoveAddressUseCase")
class RemoveAddressUseCaseTest {

    @Mock
    CustomerPersistenceGateway persistence;

    private DeliveryAddressData addressData(String street) {
        return new DeliveryAddressData(street, "123", null, "Centro", "São Paulo", "SP", "01001-000");
    }

    private Customer customerWithOneAddress() {
        return Customer.create("Maria Silva", "maria@exemplo.com", "+55 11 98888-7777", List.of(addressData("Rua das Flores")));
    }

    @Test
    @DisplayName("Removes the address and persists the customer when more than one remains")
    void givenCustomerWithTwoAddresses_whenRemovingOne_thenPersistAndReturnSuccess() {
        // given
        RemoveAddressUseCaseImpl useCase = new RemoveAddressUseCaseImpl(persistence);
        Customer customer = customerWithOneAddress();
        UUID secondId = customer.addAddress(addressData("Rua Outra")).getId().getValue();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));

        // when
        Result<?> result = useCase.execute(new RemoveAddressCommand(customer.getId().getValue(), secondId));

        // then
        assertThat(result.isSuccess()).isTrue();
        assertThat(customer.getAddresses()).hasSize(1);
        verify(persistence).save(customer);
    }

    @Test
    @DisplayName("Rejects removing the only remaining address with a conflict")
    void givenCustomerWithOneAddress_whenRemovingIt_thenReturnConflictAndDoNotSave() {
        // given
        RemoveAddressUseCaseImpl useCase = new RemoveAddressUseCaseImpl(persistence);
        Customer customer = customerWithOneAddress();
        UUID onlyId = customer.getAddresses().getFirst().getId().getValue();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));

        // when
        Result<?> result = useCase.execute(new RemoveAddressCommand(customer.getId().getValue(), onlyId));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().code()).isEqualTo(CustomerErrorCodes.ADDRESS_LAST_REMAINING.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Returns address-not-found when the address does not belong to the customer")
    void givenUnknownAddress_whenRemoving_thenReturnAddressNotFound() {
        // given
        RemoveAddressUseCaseImpl useCase = new RemoveAddressUseCaseImpl(persistence);
        Customer customer = customerWithOneAddress();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));

        // when
        Result<?> result = useCase.execute(new RemoveAddressCommand(customer.getId().getValue(), UUID.randomUUID()));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().code()).isEqualTo(CustomerErrorCodes.ADDRESS_NOT_FOUND.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Returns not-found when the customer does not exist")
    void givenUnknownCustomer_whenRemoving_thenReturnCustomerNotFound() {
        // given
        RemoveAddressUseCaseImpl useCase = new RemoveAddressUseCaseImpl(persistence);
        when(persistence.findById(any())).thenReturn(Optional.empty());

        // when
        Result<?> result = useCase.execute(new RemoveAddressCommand(UUID.randomUUID(), UUID.randomUUID()));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().code()).isEqualTo(CustomerErrorCodes.NOT_FOUND.code());
        verify(persistence, never()).save(any());
    }
}
