package com.pizzify.delivery.domain;

import com.pizzify.delivery.domain.aggregate.Courier;
import com.pizzify.delivery.domain.enums.DeliveryErrorCodes;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Courier aggregate")
class CourierTest {

    @Test
    @DisplayName("Registers an active courier trimming the fields")
    void givenValidData_whenRegistering_thenActiveCourier() {
        Courier courier = Courier.register("  João Entregador  ", "11988887777");

        assertThat(courier.isActive()).isTrue();
        assertThat(courier.getName()).isEqualTo("João Entregador");
        assertThat(courier.getPhone()).isEqualTo("11988887777");
    }

    @Test
    @DisplayName("Rejects a courier with a blank name")
    void givenBlankName_whenRegistering_thenThrowNameRequired() {
        assertThatThrownBy(() -> Courier.register("  ", "11988887777"))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(DeliveryErrorCodes.COURIER_NAME_REQUIRED));
    }

    @Test
    @DisplayName("Rejects a courier with an invalid phone (too few digits)")
    void givenInvalidPhone_whenRegistering_thenThrowPhoneInvalid() {
        assertThatThrownBy(() -> Courier.register("João", "123"))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(DeliveryErrorCodes.COURIER_PHONE_INVALID));
    }

    @Test
    @DisplayName("Deactivates a courier (and is idempotent)")
    void givenActiveCourier_whenDeactivating_thenInactiveAndIdempotent() {
        Courier courier = Courier.register("João", "11988887777");

        courier.deactivate();
        assertThat(courier.isActive()).isFalse();

        courier.deactivate();
        assertThat(courier.isActive()).isFalse();
    }
}
