package com.pizzify.identity.domain;

import com.pizzify.identity.domain.enums.IdentityErrorCodes;
import com.pizzify.identity.domain.service.PasswordPolicy;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("PasswordPolicy domain service")
class PasswordPolicyTest {

    private final PasswordPolicy policy = new PasswordPolicy();

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    @DisplayName("blank password -> identity.password.required")
    void givenBlank_whenValidating_thenRequired(String raw) {
        assertThatThrownBy(() -> policy.validate(raw))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(IdentityErrorCodes.PASSWORD_REQUIRED));
    }

    @Test
    @DisplayName("null password -> identity.password.required")
    void givenNull_whenValidating_thenRequired() {
        assertThatThrownBy(() -> policy.validate(null))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(IdentityErrorCodes.PASSWORD_REQUIRED));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1234567", "short"})
    @DisplayName("shorter than 8 chars -> identity.password.weak")
    void givenShort_whenValidating_thenWeak(String raw) {
        assertThatThrownBy(() -> policy.validate(raw))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(IdentityErrorCodes.PASSWORD_WEAK));
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345678", "a-strong-enough-password"})
    @DisplayName(">= 8 chars -> accepted")
    void givenLongEnough_whenValidating_thenNoError(String raw) {
        assertThatCode(() -> policy.validate(raw)).doesNotThrowAnyException();
    }
}
