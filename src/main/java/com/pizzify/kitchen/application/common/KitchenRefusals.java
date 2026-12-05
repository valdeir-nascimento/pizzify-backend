package com.pizzify.kitchen.application.common;

import com.pizzify.kitchen.domain.enums.KitchenErrorCodes;
import com.pizzify.shared.application.ApplicationError;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.domain.ErrorCode;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.ValidationHandler;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Traduz as recusas acumuladas no {@code Notification} para o {@link ApplicationError} da aplicação,
 * espelhando {@code OrderRefusals}: uma única recusa com código de NOT_FOUND/CONFLICT vira esse tipo;
 * o restante vira VALIDATION (422) com código de topo {@code kitchen.validation_failed} e detalhe por campo.
 */
public final class KitchenRefusals {

    private static final String VALIDATION_MESSAGE = "Dados inválidos.";

    private static final Set<ErrorCode> NOT_FOUND_CODES = Set.of(KitchenErrorCodes.KITCHEN_TICKET_NOT_FOUND);

    private static final Set<ErrorCode> CONFLICT_CODES = Set.of(
        KitchenErrorCodes.KITCHEN_TICKET_ALREADY_EXISTS,
        KitchenErrorCodes.KITCHEN_TRANSITION_INVALID,
        KitchenErrorCodes.KITCHEN_CANCEL_NOT_ALLOWED
    );

    private KitchenRefusals() {
    }

    public static ApplicationError ticketNotFound() {
        return ApplicationError.of(
            ErrorType.NOT_FOUND,
            KitchenErrorCodes.KITCHEN_TICKET_NOT_FOUND.code(),
            "Comanda não encontrada."
        );
    }

    public static ApplicationError from(final ValidationHandler notification) {
        final List<ErrorMessage> errors = notification.getErrors();
        final ErrorType type = typeOf(errors);

        if (type == ErrorType.VALIDATION) {
            return new ApplicationError(
                ErrorType.VALIDATION,
                KitchenErrorCodes.VALIDATION_FAILED.code(),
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
