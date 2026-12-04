package com.pizzify.customer.domain;

import com.pizzify.customer.domain.enums.CustomerErrorCodes;
import com.pizzify.customer.domain.valueobject.Email;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Email value object")
class EmailTest {

    @Test
    @DisplayName("Normalizes a mixed-case email to lowercase")
    void givenMixedCaseEmail_whenCreating_thenNormalizeToLowercase() {
        // when
        Email email = Email.of("Maria@Exemplo.COM");

        // then
        assertThat(email).isNotNull();
        assertThat(email.value()).isEqualTo("maria@exemplo.com");
    }

    @Test
    @DisplayName("Rejects a blank email with a required error")
    void givenBlankEmail_whenCreating_thenThrowRequiredError() {
        // when / then
        assertThatThrownBy(() -> Email.of("  "))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(CustomerErrorCodes.EMAIL_REQUIRED));
    }

    @Test
    @DisplayName("Rejects a malformed email with an invalid error")
    void givenMalformedEmail_whenCreating_thenThrowInvalidError() {
        // when / then
        assertThatThrownBy(() -> Email.of("invalido"))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(CustomerErrorCodes.EMAIL_INVALID));
    }
}
