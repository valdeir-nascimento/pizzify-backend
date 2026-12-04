package com.pizzify.customer.domain;

import com.pizzify.customer.domain.enums.CustomerErrorCodes;
import com.pizzify.customer.domain.valueobject.Cep;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Cep value object")
class CepTest {

    @Test
    @DisplayName("Normalizes a masked CEP to 8 digits")
    void givenMaskedCep_whenCreating_thenNormalizeToEightDigits() {
        // when
        Cep cep = Cep.of("01001-000");

        // then
        assertThat(cep.value()).isEqualTo("01001000");
    }

    @Test
    @DisplayName("Keeps an unmasked 8-digit CEP unchanged")
    void givenUnmaskedCep_whenCreating_thenKeepDigits() {
        // when
        Cep cep = Cep.of("01001000");

        // then
        assertThat(cep.value()).isEqualTo("01001000");
    }

    @Test
    @DisplayName("Rejects a blank CEP with a required error")
    void givenBlankCep_whenCreating_thenThrowRequiredError() {
        // when / then
        assertThatThrownBy(() -> Cep.of("  "))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(CustomerErrorCodes.ADDR_ZIP_REQUIRED));
    }

    @Test
    @DisplayName("Rejects a CEP with the wrong number of digits as invalid")
    void givenWrongLengthCep_whenCreating_thenThrowInvalidError() {
        // when / then
        assertThatThrownBy(() -> Cep.of("1234"))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(CustomerErrorCodes.ADDR_ZIP_INVALID));
    }

    @Test
    @DisplayName("Rejects a CEP containing letters as invalid")
    void givenAlphanumericCep_whenCreating_thenThrowInvalidError() {
        // when / then
        assertThatThrownBy(() -> Cep.of("0100A000"))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(CustomerErrorCodes.ADDR_ZIP_INVALID));
    }
}
