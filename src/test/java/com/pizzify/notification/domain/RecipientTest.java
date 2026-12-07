package com.pizzify.notification.domain;

import com.pizzify.notification.domain.enums.NotificationErrorCodes;
import com.pizzify.notification.domain.valueobject.Recipient;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Recipient value object")
class RecipientTest {

    @Test
    @DisplayName("Creates a recipient with a name and a channel address")
    void givenNameAndAddress_whenCreating_thenRecipient() {
        Recipient recipient = Recipient.of("Maria", "maria@pizzify.com");

        assertThat(recipient.getName()).isEqualTo("Maria");
        assertThat(recipient.getChannelAddress()).isEqualTo("maria@pizzify.com");
    }

    @Test
    @DisplayName("Rejects a blank name")
    void givenBlankName_whenCreating_thenThrowInvalid() {
        assertThatThrownBy(() -> Recipient.of("  ", "maria@pizzify.com"))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(NotificationErrorCodes.NOTIFICATION_RECIPIENT_INVALID));
    }

    @Test
    @DisplayName("Rejects a blank channel address")
    void givenBlankAddress_whenCreating_thenThrowInvalid() {
        assertThatThrownBy(() -> Recipient.of("Maria", ""))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(NotificationErrorCodes.NOTIFICATION_RECIPIENT_INVALID));
    }

    @Test
    @DisplayName("Is equal by value")
    void givenSameValues_whenComparing_thenEqual() {
        assertThat(Recipient.of("Maria", "maria@pizzify.com"))
            .isEqualTo(Recipient.of("Maria", "maria@pizzify.com"));
    }
}
