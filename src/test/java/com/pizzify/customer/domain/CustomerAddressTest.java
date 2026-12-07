package com.pizzify.customer.domain;

import com.pizzify.customer.domain.aggregate.AddressId;
import com.pizzify.customer.domain.aggregate.Customer;
import com.pizzify.customer.domain.aggregate.DeliveryAddress;
import com.pizzify.customer.domain.enums.CustomerErrorCodes;
import com.pizzify.customer.domain.valueobject.DeliveryAddressData;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Customer address management")
class CustomerAddressTest {

    private DeliveryAddressData addressData(String street) {
        return new DeliveryAddressData(street, "123", null, "Centro", "São Paulo", "SP", "01001-000");
    }

    private Customer customerWithOneAddress() {
        return Customer.create("Maria Silva", "maria@exemplo.com", "+55 11 98888-7777",
            List.of(addressData("Rua das Flores")));
    }

    private AddressId firstAddressId(Customer customer) {
        return customer.getAddresses().getFirst().getId();
    }

    @Test
    @DisplayName("Marks the first created address as the default one")
    void givenNewCustomer_whenCreated_thenFirstAddressIsDefault() {
        // when
        Customer customer = customerWithOneAddress();

        // then
        assertThat(customer.getAddresses()).hasSize(1);
        assertThat(customer.getAddresses().getFirst().isDefault()).isTrue();
    }

    @Test
    @DisplayName("Adds a second address keeping its own identity and not making it default")
    void givenCustomerWithOneAddress_whenAddingAnother_thenItIsAddedAndNotDefault() {
        // given
        Customer customer = customerWithOneAddress();

        // when
        DeliveryAddress added = customer.addAddress(addressData("Rua Nova"));

        // then
        assertThat(customer.getAddresses()).hasSize(2);
        assertThat(added.getId()).isNotNull();
        assertThat(added.isDefault()).isFalse();
    }

    @Test
    @DisplayName("Accumulates validation errors when adding an invalid address")
    void givenInvalidAddress_whenAdding_thenThrowWithAllErrors() {
        // given
        Customer customer = customerWithOneAddress();
        DeliveryAddressData invalid = new DeliveryAddressData("", "", null, "", "", "SPX", "");

        // when / then
        assertThatThrownBy(() -> customer.addAddress(invalid))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(CustomerErrorCodes.ADDR_STREET_REQUIRED,
                    CustomerErrorCodes.ADDR_STATE_INVALID,
                    CustomerErrorCodes.ADDR_ZIP_REQUIRED));
    }

    @Test
    @DisplayName("Rejects adding an address to an inactive customer")
    void givenInactiveCustomer_whenAddingAddress_thenThrowInactiveError() {
        // given
        Customer customer = customerWithOneAddress();
        customer.deactivate();

        // when / then
        assertThatThrownBy(() -> customer.addAddress(addressData("Rua Nova")))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(CustomerErrorCodes.INACTIVE));
    }

    @Test
    @DisplayName("Updates an address preserving its id and leaving the others untouched")
    void givenCustomerWithTwoAddresses_whenUpdatingOne_thenIdIsPreservedAndOthersUnchanged() {
        // given
        Customer customer = customerWithOneAddress();
        AddressId firstId = firstAddressId(customer);
        DeliveryAddress other = customer.addAddress(addressData("Rua Outra"));

        // when
        DeliveryAddress updated = customer.updateAddress(firstId,
            new DeliveryAddressData("Rua Editada", "999", "Apto 1", "Centro", "São Paulo", "SP", "01001-000"));

        // then
        assertThat(updated.getId()).isEqualTo(firstId);
        assertThat(updated.getStreet()).isEqualTo("Rua Editada");
        assertThat(updated.getNumber()).isEqualTo("999");
        assertThat(updated.isDefault()).isTrue();
        assertThat(customer.getAddresses()).anySatisfy(address -> {
            assertThat(address.getId()).isEqualTo(other.getId());
            assertThat(address.getStreet()).isEqualTo("Rua Outra");
        });
    }

    @Test
    @DisplayName("Rejects updating an address that does not belong to the customer")
    void givenUnknownAddressId_whenUpdating_thenThrowNotFound() {
        // given
        Customer customer = customerWithOneAddress();

        // when / then
        assertThatThrownBy(() -> customer.updateAddress(AddressId.newId(), addressData("Rua X")))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(CustomerErrorCodes.ADDRESS_NOT_FOUND));
    }

    @Test
    @DisplayName("Rejects removing the only remaining address")
    void givenCustomerWithOneAddress_whenRemovingIt_thenThrowLastRemaining() {
        // given
        Customer customer = customerWithOneAddress();
        AddressId onlyId = firstAddressId(customer);

        // when / then
        assertThatThrownBy(() -> customer.removeAddress(onlyId))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(CustomerErrorCodes.ADDRESS_LAST_REMAINING));
        assertThat(customer.getAddresses()).hasSize(1);
    }

    @Test
    @DisplayName("Promotes another address to default when the default one is removed")
    void givenDefaultAmongMany_whenRemovingTheDefault_thenAnotherBecomesDefault() {
        // given
        Customer customer = customerWithOneAddress();
        AddressId defaultId = firstAddressId(customer);
        DeliveryAddress other = customer.addAddress(addressData("Rua Outra"));

        // when
        customer.removeAddress(defaultId);

        // then
        assertThat(customer.getAddresses()).hasSize(1);
        assertThat(customer.getAddresses().getFirst().getId()).isEqualTo(other.getId());
        assertThat(customer.getAddresses().getFirst().isDefault()).isTrue();
    }

    @Test
    @DisplayName("Makes the target the single default when setting a new default")
    void givenAnotherAddress_whenSettingItAsDefault_thenItBecomesTheOnlyDefault() {
        // given
        Customer customer = customerWithOneAddress();
        AddressId firstId = firstAddressId(customer);
        DeliveryAddress other = customer.addAddress(addressData("Rua Outra"));

        // when
        customer.setDefaultAddress(other.getId());

        // then
        assertThat(customer.getAddresses())
            .filteredOn(DeliveryAddress::isDefault)
            .extracting(address -> address.getId())
            .containsExactly(other.getId());
        assertThat(customer.getAddresses().stream().filter(a -> a.getId().equals(firstId)).findFirst())
            .get()
            .satisfies(address -> assertThat(address.isDefault()).isFalse());
    }

    @Test
    @DisplayName("Keeps exactly one default when setting the current default again")
    void givenAlreadyDefault_whenSettingItAsDefaultAgain_thenStillExactlyOneDefault() {
        // given
        Customer customer = customerWithOneAddress();
        customer.addAddress(addressData("Rua Outra"));
        AddressId defaultId = firstAddressId(customer);

        // when
        customer.setDefaultAddress(defaultId);

        // then
        assertThat(customer.getAddresses()).filteredOn(DeliveryAddress::isDefault).hasSize(1);
        assertThat(customer.getAddresses().getFirst().getId()).isEqualTo(defaultId);
    }

    @Test
    @DisplayName("Rejects setting as default an address that does not belong to the customer")
    void givenUnknownAddressId_whenSettingDefault_thenThrowNotFound() {
        // given
        Customer customer = customerWithOneAddress();

        // when / then
        assertThatThrownBy(() -> customer.setDefaultAddress(AddressId.newId()))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(CustomerErrorCodes.ADDRESS_NOT_FOUND));
    }
}
