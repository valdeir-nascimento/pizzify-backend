package com.pizzify.application.customer.address.retrieve.list;

import com.pizzify.customer.application.address.retrieve.list.ListAddressesQuery;
import com.pizzify.customer.application.address.retrieve.list.ListAddressesUseCaseImpl;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ListAddressesUseCase")
class ListAddressesUseCaseTest {

    @Mock
    CustomerPersistenceGateway persistence;

    private DeliveryAddressData addressData(String street) {
        return new DeliveryAddressData(street, "123", null, "Centro", "São Paulo", "SP", "01001-000");
    }

    private Customer customerWithOneAddress() {
        return Customer.create("Maria Silva", "maria@exemplo.com", "+55 11 98888-7777", List.of(addressData("Rua das Flores")));
    }

    @Test
    @DisplayName("Returns all addresses of the customer, flagging the default one")
    void givenCustomerWithAddresses_whenListing_thenReturnAllWithDefault() {
        // given
        ListAddressesUseCaseImpl useCase = new ListAddressesUseCaseImpl(persistence);
        Customer customer = customerWithOneAddress();
        customer.addAddress(addressData("Rua Outra"));
        when(persistence.findById(any())).thenReturn(Optional.of(customer));

        // when
        Result<List<AddressResponse>> result = useCase.execute(new ListAddressesQuery(customer.getId().getValue()));

        // then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value()).hasSize(2);
        assertThat(result.value()).filteredOn(AddressResponse::isDefault).hasSize(1);
    }

    @Test
    @DisplayName("Returns not-found when the customer does not exist")
    void givenUnknownCustomer_whenListing_thenReturnNotFound() {
        // given
        ListAddressesUseCaseImpl useCase = new ListAddressesUseCaseImpl(persistence);
        when(persistence.findById(any())).thenReturn(Optional.empty());

        // when
        Result<?> result = useCase.execute(new ListAddressesQuery(UUID.randomUUID()));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().code()).isEqualTo(CustomerErrorCodes.NOT_FOUND.code());
    }
}
