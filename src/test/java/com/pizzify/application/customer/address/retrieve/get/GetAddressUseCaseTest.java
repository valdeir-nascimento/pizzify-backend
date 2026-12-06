package com.pizzify.application.customer.address.retrieve.get;

import com.pizzify.customer.application.address.retrieve.get.GetAddressQuery;
import com.pizzify.customer.application.address.retrieve.get.GetAddressUseCaseImpl;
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
@DisplayName("GetAddressUseCase")
class GetAddressUseCaseTest {

    @Mock
    CustomerPersistenceGateway persistence;

    private Customer customerWithOneAddress() {
        return Customer.create("Maria Silva", "maria@exemplo.com", "+55 11 98888-7777",
            List.of(new DeliveryAddressData("Rua das Flores", "123", null, "Centro", "São Paulo", "SP", "01001-000")));
    }

    @Test
    @DisplayName("Returns the address when it belongs to the customer")
    void givenExistingAddress_whenFetching_thenReturnIt() {
        // given
        GetAddressUseCaseImpl useCase = new GetAddressUseCaseImpl(persistence);
        Customer customer = customerWithOneAddress();
        UUID addressId = customer.getAddresses().getFirst().getId().getValue();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));

        // when
        Result<AddressResponse> result = useCase.execute(new GetAddressQuery(customer.getId().getValue(), addressId));

        // then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().id()).isEqualTo(addressId);
    }

    @Test
    @DisplayName("Returns address-not-found when the address does not belong to the customer")
    void givenUnknownAddress_whenFetching_thenReturnAddressNotFound() {
        // given
        GetAddressUseCaseImpl useCase = new GetAddressUseCaseImpl(persistence);
        Customer customer = customerWithOneAddress();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));

        // when
        Result<?> result = useCase.execute(new GetAddressQuery(customer.getId().getValue(), UUID.randomUUID()));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().code()).isEqualTo(CustomerErrorCodes.ADDRESS_NOT_FOUND.code());
    }

    @Test
    @DisplayName("Returns not-found when the customer does not exist")
    void givenUnknownCustomer_whenFetching_thenReturnCustomerNotFound() {
        // given
        GetAddressUseCaseImpl useCase = new GetAddressUseCaseImpl(persistence);
        when(persistence.findById(any())).thenReturn(Optional.empty());

        // when
        Result<?> result = useCase.execute(new GetAddressQuery(UUID.randomUUID(), UUID.randomUUID()));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().code()).isEqualTo(CustomerErrorCodes.NOT_FOUND.code());
    }
}
