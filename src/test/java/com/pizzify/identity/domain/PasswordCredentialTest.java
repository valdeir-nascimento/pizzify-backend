package com.pizzify.identity.domain;

import com.pizzify.identity.domain.valueobject.PasswordCredential;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("PasswordCredential value object")
class PasswordCredentialTest {

    @Test
    @DisplayName("holds the opaque hash")
    void givenHash_whenCreating_thenHashKept() {
        PasswordCredential credential = PasswordCredential.of("$2a$10$opaqueHashValue");

        assertThat(credential.hash()).isEqualTo("$2a$10$opaqueHashValue");
    }

    @Test
    @DisplayName("toString masks the hash (never leaks the secret)")
    void givenCredential_whenToString_thenMasked() {
        PasswordCredential credential = PasswordCredential.of("$2a$10$opaqueHashValue");

        assertThat(credential.toString())
            .isEqualTo("PasswordCredential[PROTECTED]")
            .doesNotContain("opaqueHashValue");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    @DisplayName("rejects a blank hash")
    void givenBlankHash_whenCreating_thenRejected(String raw) {
        assertThatThrownBy(() -> PasswordCredential.of(raw))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("rejects a null hash")
    void givenNullHash_whenCreating_thenRejected() {
        assertThatThrownBy(() -> PasswordCredential.of(null))
            .isInstanceOf(IllegalArgumentException.class);
    }
}
