package com.pizzify.identity.domain;

import com.pizzify.identity.domain.enums.IdentityErrorCodes;
import com.pizzify.identity.domain.valueobject.LoginIdentifier;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("LoginIdentifier value object")
class LoginIdentifierTest {

    @Test
    @DisplayName("normalizes to trimmed lowercase")
    void givenMixedCaseWithSpaces_whenCreating_thenNormalized() {
        LoginIdentifier login = LoginIdentifier.of("  Person@Pizzify.COM  ");

        assertThat(login.value()).isEqualTo("person@pizzify.com");
    }

    @Test
    @DisplayName("equality is by normalized value")
    void givenSameEmailDifferentCase_whenComparing_thenEqual() {
        assertThat(LoginIdentifier.of("A@B.com")).isEqualTo(LoginIdentifier.of("a@b.com"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    @DisplayName("rejects blank -> identity.loginIdentifier.required")
    void givenBlank_whenCreating_thenRequired(String raw) {
        assertThatThrownBy(() -> LoginIdentifier.of(raw))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(IdentityErrorCodes.LOGIN_IDENTIFIER_REQUIRED));
    }

    @Test
    @DisplayName("rejects null -> identity.loginIdentifier.required")
    void givenNull_whenCreating_thenRequired() {
        assertThatThrownBy(() -> LoginIdentifier.of(null))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(IdentityErrorCodes.LOGIN_IDENTIFIER_REQUIRED));
    }

    @ParameterizedTest
    @ValueSource(strings = {"not-an-email", "missing@domain", "@pizzify.com", "a b@pizzify.com"})
    @DisplayName("rejects malformed e-mail -> identity.loginIdentifier.invalid")
    void givenMalformed_whenCreating_thenInvalid(String raw) {
        assertThatThrownBy(() -> LoginIdentifier.of(raw))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(IdentityErrorCodes.LOGIN_IDENTIFIER_INVALID));
    }
}
