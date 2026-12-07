package com.pizzify.notification.application.common;

import com.pizzify.notification.domain.enums.NotificationErrorCodes;
import com.pizzify.shared.application.ApplicationError;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.domain.ErrorCode;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.ValidationHandler;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class NotificationRefusals {

    private static final String VALIDATION_MESSAGE = "Dados inválidos.";

    private static final Set<ErrorCode> NOT_FOUND_CODES = Set.of(
        NotificationErrorCodes.NOTIFICATION_NOT_FOUND,
        NotificationErrorCodes.NOTIFICATION_ORDER_NOT_FOUND,
        NotificationErrorCodes.NOTIFICATION_CUSTOMER_NOT_FOUND
    );

    private static final Set<ErrorCode> CONFLICT_CODES = Set.of(
        NotificationErrorCodes.NOTIFICATION_DUPLICATE,
        NotificationErrorCodes.NOTIFICATION_ALREADY_SENT
    );

    private NotificationRefusals() {
    }

    public static ApplicationError notificationNotFound() {
        return ApplicationError.of(
            ErrorType.NOT_FOUND,
            NotificationErrorCodes.NOTIFICATION_NOT_FOUND.code(),
            "Aviso não encontrado."
        );
    }

    public static ApplicationError from(final ValidationHandler notification) {
        final List<ErrorMessage> errors = notification.getErrors();
        final ErrorType type = typeOf(errors);

        if (type == ErrorType.VALIDATION) {
            return new ApplicationError(
                ErrorType.VALIDATION,
                NotificationErrorCodes.NOTIFICATION_VALIDATION_FAILED.code(),
                VALIDATION_MESSAGE,
                details(errors)
            );
        }

        final ErrorMessage first = errors.getFirst();
        return ApplicationError.of(type, first.code().code(), first.message());
    }

    private static ErrorType typeOf(final List<ErrorMessage> errors) {
        if (errors.size() == 1 && errors.getFirst().code() != null) {
            final ErrorCode code = errors.getFirst().code();
            if (NOT_FOUND_CODES.contains(code)) {
                return ErrorType.NOT_FOUND;
            }
            if (CONFLICT_CODES.contains(code)) {
                return ErrorType.CONFLICT;
            }
        }
        return ErrorType.VALIDATION;
    }

    private static Map<String, String> details(final List<ErrorMessage> errors) {
        final Map<String, String> details = new LinkedHashMap<>();
        for (final ErrorMessage error : errors) {
            final String field = error.field() == null ? "" : error.field();
            details.merge(field, error.message(), (existing, next) -> existing + " " + next);
        }
        return details;
    }
}
