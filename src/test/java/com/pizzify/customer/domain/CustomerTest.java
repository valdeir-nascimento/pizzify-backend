package com.pizzify.customer.domain;

import com.pizzify.customer.domain.aggregate.Customer;
import com.pizzify.customer.domain.enums.CustomerErrorCodes;
import com.pizzify.customer.domain.enums.CustomerStatus;
import com.pizzify.customer.domain.valueobject.DeliveryAddressData;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Customer aggregate")
class CustomerTest {

    private static final String VALID_EMAIL = "maria@exemplo.com";
    private static final String VALID_PHONE = "+55 11 98888-7777";

    private DeliveryAddressData validAddress() {
        return new DeliveryAddressData("Rua das Flores", "123", null, "Centro",
            "São Paulo", "SP", "01001-000");
    }

    private Customer validCustomer() {
        return Customer.create("Maria Silva", VALID_EMAIL, VALID_PHONE, List.of(validAddress()));
    }

    @Test
    @DisplayName("Creates an active customer from valid data")
    void givenValidData_whenCreating_thenCustomerIsActive() {
        // when
        Customer customer = validCustomer();

        // then
        assertThat(customer).isNotNull();
        assertThat(customer.getStatus()).isEqualTo(CustomerStatus.ACTIVE);
        assertThat(customer.getAddresses()).hasSize(1);
    }

    @Test
    @DisplayName("Does not create a customer with a blank name")
    void givenBlankName_whenCreating_thenThrowNameRequiredError() {
        // when / then
        assertThatThrownBy(() -> Customer.create("  ", VALID_EMAIL, VALID_PHONE, List.of(validAddress())))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(CustomerErrorCodes.NAME_REQUIRED));
    }

    @Test
    @DisplayName("Does not create a customer without any delivery address")
    void givenNoAddress_whenCreating_thenThrowAddressRequiredError() {
        // when / then
        assertThatThrownBy(() -> Customer.create("Maria Silva", VALID_EMAIL, VALID_PHONE, List.of()))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(CustomerErrorCodes.ADDRESS_REQUIRED));
    }

    @Test
    @DisplayName("Accumulates every validation error in a single refusal")
    void givenMultipleInvalidFields_whenCreating_thenAccumulateAllErrors() {
        // when / then
        assertThatThrownBy(() -> Customer.create("", "invalido", "x", List.of()))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(CustomerErrorCodes.EMAIL_INVALID,
                    CustomerErrorCodes.PHONE_INVALID,
                    CustomerErrorCodes.NAME_REQUIRED,
                    CustomerErrorCodes.ADDRESS_REQUIRED));
    }

    @Test
    @DisplayName("Deactivates an active customer")
    void givenActiveCustomer_whenDeactivating_thenStatusBecomesInactive() {
        // given
        Customer customer = validCustomer();

        // when
        customer.deactivate();

        // then
        assertThat(customer.getStatus()).isEqualTo(CustomerStatus.INACTIVE);
    }

    @Test
    @DisplayName("Rejects deactivating a customer that is already inactive")
    void givenInactiveCustomer_whenDeactivating_thenThrowAlreadyInactiveError() {
        // given
        Customer customer = validCustomer();
        customer.deactivate();

        // when / then
        assertThatThrownBy(customer::deactivate)
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(CustomerErrorCodes.ALREADY_INACTIVE));
        assertThat(customer.getStatus()).isEqualTo(CustomerStatus.INACTIVE);
    }

    @Test
    @DisplayName("Updates the customer data when valid")
    void givenExistingCustomer_whenUpdating_thenDataIsChanged() {
        // given
        Customer customer = validCustomer();

        // when
        customer.update("Maria Souza", "souza@exemplo.com", "+55 11 97777-6666");

        // then
        assertThat(customer.getName()).isEqualTo("Maria Souza");
        assertThat(customer.getEmail().value()).isEqualTo("souza@exemplo.com");
    }
}
