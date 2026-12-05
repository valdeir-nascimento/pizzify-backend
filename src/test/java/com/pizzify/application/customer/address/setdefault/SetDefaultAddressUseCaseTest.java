package com.pizzify.application.customer.address.setdefault;

import com.pizzify.customer.application.address.setdefault.SetDefaultAddressCommand;
import com.pizzify.customer.application.address.setdefault.SetDefaultAddressUseCaseImpl;
import com.pizzify.customer.application.common.AddressResponse;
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
@DisplayName("SetDefaultAddressUseCase")
class SetDefaultAddressUseCaseTest {

    @Mock
    CustomerPersistenceGateway persistence;

    private DeliveryAddressData addressData(String street) {
        return new DeliveryAddressData(street, "123", null, "Centro", "São Paulo", "SP", "01001-000");
    }

    private Customer customerWithOneAddress() {
        return Customer.create("Maria Silva", "maria@exemplo.com", "+55 11 98888-7777", List.of(addressData("Rua das Flores")));
    }

    @Test
    @DisplayName("Makes the target the single default and persists the customer")
    void givenAnotherAddress_whenSettingDefault_thenPersistAndReturnDefault() {
        // given
        SetDefaultAddressUseCaseImpl useCase = new SetDefaultAddressUseCaseImpl(persistence);
        Customer customer = customerWithOneAddress();
        UUID secondId = customer.addAddress(addressData("Rua Outra")).getId().getValue();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));

        // when
        Result<AddressResponse> result = useCase.execute(new SetDefaultAddressCommand(customer.getId().getValue(), secondId));

        // then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().isDefault()).isTrue();
        assertThat(result.value().id()).isEqualTo(secondId);
        verify(persistence).save(customer);
    }

    @Test
    @DisplayName("Keeps exactly one default when setting the current default again")
    void givenCurrentDefault_whenSettingItAgain_thenRemainSuccessful() {
        // given
        SetDefaultAddressUseCaseImpl useCase = new SetDefaultAddressUseCaseImpl(persistence);
        Customer customer = customerWithOneAddress();
        customer.addAddress(addressData("Rua Outra"));
        UUID defaultId = customer.getAddresses().getFirst().getId().getValue();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));

        // when
        Result<AddressResponse> result = useCase.execute(new SetDefaultAddressCommand(customer.getId().getValue(), defaultId));

        // then
        assertThat(result.isSuccess()).isTrue();
        assertThat(customer.getAddresses().stream().filter(a -> a.isDefault()).count()).isEqualTo(1);
        verify(persistence).save(customer);
    }

    @Test
    @DisplayName("Returns address-not-found when the address does not belong to the customer")
    void givenUnknownAddress_whenSettingDefault_thenReturnAddressNotFound() {
        // given
        SetDefaultAddressUseCaseImpl useCase = new SetDefaultAddressUseCaseImpl(persistence);
        Customer customer = customerWithOneAddress();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));

        // when
        Result<?> result = useCase.execute(new SetDefaultAddressCommand(customer.getId().getValue(), UUID.randomUUID()));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().code()).isEqualTo(CustomerErrorCodes.ADDRESS_NOT_FOUND.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects setting a default on an inactive customer with a conflict")
    void givenInactiveCustomer_whenSettingDefault_thenReturnConflict() {
        // given
        SetDefaultAddressUseCaseImpl useCase = new SetDefaultAddressUseCaseImpl(persistence);
        Customer customer = customerWithOneAddress();
        UUID addressId = customer.getAddresses().getFirst().getId().getValue();
        customer.deactivate();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));

        // when
        Result<?> result = useCase.execute(new SetDefaultAddressCommand(customer.getId().getValue(), addressId));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().code()).isEqualTo(CustomerErrorCodes.INACTIVE.code());
        verify(persistence, never()).save(any());
    }
}
