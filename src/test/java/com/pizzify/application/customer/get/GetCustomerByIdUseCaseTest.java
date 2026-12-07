package com.pizzify.application.customer.get;

import com.pizzify.customer.application.retrieve.get.GetCustomerByIdQuery;
import com.pizzify.customer.application.retrieve.get.GetCustomerByIdUseCaseImpl;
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
@DisplayName("GetCustomerByIdUseCase")
class GetCustomerByIdUseCaseTest {

    @Mock
    CustomerPersistenceGateway persistence;

    private Customer sampleCustomer() {
        DeliveryAddressData address = new DeliveryAddressData("Rua", "1", null, "Centro", "São Paulo", "SP", "01001-000");
        return Customer.create("Maria", "maria@exemplo.com", "+55 11 98888-7777", List.of(address));
    }

    @Test
    @DisplayName("Returns the customer when it exists")
    void givenExistingCustomerId_whenFetching_thenReturnSuccess() {
        // given
        GetCustomerByIdUseCaseImpl useCase = new GetCustomerByIdUseCaseImpl(persistence);
        Customer customer = sampleCustomer();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));

        // when
        Result<?> result = useCase.execute(new GetCustomerByIdQuery(customer.getId().getValue()));

        // then
        assertThat(result.isSuccess()).isTrue();
    }

    @Test
    @DisplayName("Returns not-found when no customer matches the id")
    void givenUnknownCustomerId_whenFetching_thenReturnNotFound() {
        // given
        GetCustomerByIdUseCaseImpl useCase = new GetCustomerByIdUseCaseImpl(persistence);
        when(persistence.findById(any())).thenReturn(Optional.empty());

        // when
        Result<?> result = useCase.execute(new GetCustomerByIdQuery(UUID.randomUUID()));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().code()).isEqualTo(CustomerErrorCodes.NOT_FOUND.code());
    }
}
