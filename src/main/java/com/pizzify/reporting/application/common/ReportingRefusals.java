package com.pizzify.reporting.application.common;

import com.pizzify.reporting.domain.enums.ReportingErrorCodes;
import com.pizzify.shared.application.ApplicationError;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.ValidationHandler;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ReportingRefusals {

    private static final String VALIDATION_MESSAGE = "Dados inválidos.";

    private ReportingRefusals() {
    }

    public static ApplicationError from(final ValidationHandler notification) {
        return new ApplicationError(
            ErrorType.VALIDATION,
            ReportingErrorCodes.VALIDATION_FAILED.code(),
            VALIDATION_MESSAGE,
            details(notification.getErrors()));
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
