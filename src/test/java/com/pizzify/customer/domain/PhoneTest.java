package com.pizzify.customer.domain;

import com.pizzify.customer.domain.enums.CustomerErrorCodes;
import com.pizzify.customer.domain.valueobject.Phone;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatNoException;

@DisplayName("Phone value object")
class PhoneTest {

    @Test
    @DisplayName("Accepts a well-formed Brazilian phone number")
    void givenValidPhone_whenCreating_thenReturnPhone() {
        // when / then
        assertThatNoException().isThrownBy(() -> Phone.of("+55 11 98888-7777"));
    }

    @Test
    @DisplayName("Rejects a blank phone with a required error")
    void givenBlankPhone_whenCreating_thenThrowRequiredError() {
        // when / then
        assertThatThrownBy(() -> Phone.of(""))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(CustomerErrorCodes.PHONE_REQUIRED));
    }

    @Test
    @DisplayName("Rejects a phone with too few digits as invalid")
    void givenTooShortPhone_whenCreating_thenThrowInvalidError() {
        // when / then
        assertThatThrownBy(() -> Phone.of("123"))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(CustomerErrorCodes.PHONE_INVALID));
    }
}
