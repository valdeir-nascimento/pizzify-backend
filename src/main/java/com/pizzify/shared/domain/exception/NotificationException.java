package com.pizzify.shared.domain.exception;

import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.List;

/**
 * Recusa que reúne as violações acumuladas num {@code Notification}: uma validação que falhou em
 * vários campos, cada um com o seu código, numa recusa só.
 */
public class NotificationException extends DomainException {

    protected NotificationException(final String message, final List<ErrorMessage> errors) {
        super(message, errors);
    }

    public static NotificationException with(final List<ErrorMessage> errors) {
        return new NotificationException(messageOf(errors), List.copyOf(errors));
    }

    private static String messageOf(final List<ErrorMessage> errors) {
        return errors.isEmpty() ? "" : errors.getFirst().message();
    }
}
