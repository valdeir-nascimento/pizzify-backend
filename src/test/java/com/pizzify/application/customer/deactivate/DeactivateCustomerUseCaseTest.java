package com.pizzify.application.customer.deactivate;

import com.pizzify.customer.application.deactivate.DeactivateCustomerCommand;
import com.pizzify.customer.application.deactivate.DeactivateCustomerUseCaseImpl;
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
@DisplayName("DeactivateCustomerUseCase")
class DeactivateCustomerUseCaseTest {

    @Mock
    CustomerPersistenceGateway persistence;

    private Customer sampleCustomer() {
        DeliveryAddressData address = new DeliveryAddressData("Rua", "1", null, "Centro", "São Paulo", "SP", "01001-000");
        return Customer.create("Maria", "maria@exemplo.com", "+55 11 98888-7777", List.of(address));
    }

    @Test
    @DisplayName("Deactivates an active customer and persists the change")
    void givenActiveCustomer_whenDeactivating_thenPersistAndReturnSuccess() {
        // given
        DeactivateCustomerUseCaseImpl useCase = new DeactivateCustomerUseCaseImpl(persistence);
        Customer customer = sampleCustomer();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));

        // when
        Result<?> result = useCase.execute(new DeactivateCustomerCommand(customer.getId().getValue()));

        // then
        assertThat(result.isSuccess()).isTrue();
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Rejects deactivating a customer that is already inactive")
    void givenInactiveCustomer_whenDeactivating_thenReturnConflictAndDoNotSave() {
        // given
        DeactivateCustomerUseCaseImpl useCase = new DeactivateCustomerUseCaseImpl(persistence);
        Customer customer = sampleCustomer();
        customer.deactivate();
        when(persistence.findById(any())).thenReturn(Optional.of(customer));

        // when
        Result<?> result = useCase.execute(new DeactivateCustomerCommand(customer.getId().getValue()));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().code()).isEqualTo(CustomerErrorCodes.ALREADY_INACTIVE.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Returns not-found when the customer does not exist")
    void givenUnknownCustomerId_whenDeactivating_thenReturnNotFound() {
        // given
        DeactivateCustomerUseCaseImpl useCase = new DeactivateCustomerUseCaseImpl(persistence);
        when(persistence.findById(any())).thenReturn(Optional.empty());

        // when
        Result<?> result = useCase.execute(new DeactivateCustomerCommand(UUID.randomUUID()));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().code()).isEqualTo(CustomerErrorCodes.NOT_FOUND.code());
        verify(persistence, never()).save(any());
    }
}
