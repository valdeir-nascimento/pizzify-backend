package com.pizzify.customer.application.common;

import com.pizzify.customer.domain.enums.CustomerErrorCodes;
import com.pizzify.shared.application.ApplicationError;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.domain.ErrorCode;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.ValidationHandler;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Traduz as recusas do domínio Clientes em {@link ApplicationError}, no limite da aplicação.
 *
 * <p>O domínio acumula as violações num {@link ValidationHandler} (o {@code Notification} do caso de
 * uso); é aqui que elas viram o erro equivalente da aplicação, com o {@link ErrorType} que a
 * apresentação mapeia para o status HTTP.
 */
public final class CustomerRefusals {

    private static final String VALIDATION_MESSAGE = "Dados inválidos.";

    private CustomerRefusals() {
    }

    public static ApplicationError notFound() {
        return ApplicationError.of(
            ErrorType.NOT_FOUND, CustomerErrorCodes.NOT_FOUND.code(), "Cliente não encontrado.");
    }

    public static ApplicationError addressNotFound() {
        return ApplicationError.of(
            ErrorType.NOT_FOUND, CustomerErrorCodes.ADDRESS_NOT_FOUND.code(), "Endereço não encontrado.");
    }

    public static ApplicationError cepNotFound() {
        return ApplicationError.of(
            ErrorType.NOT_FOUND, CustomerErrorCodes.CEP_NOT_FOUND.code(), "CEP não encontrado.");
    }

    public static ApplicationError cepLookupUnavailable() {
        return ApplicationError.of(
            ErrorType.DEPENDENCY_UNAVAILABLE, CustomerErrorCodes.CEP_LOOKUP_UNAVAILABLE.code(),
            "Preenchimento automático temporariamente indisponível. Preencha o endereço manualmente.");
    }

    public static ApplicationError from(final ValidationHandler notification) {
        final List<ErrorMessage> errors = notification.getErrors();
        final ErrorType type = typeOf(errors);

        if (type == ErrorType.VALIDATION) {
            return new ApplicationError(
                ErrorType.VALIDATION, CustomerErrorCodes.VALIDATION_FAILED.code(), VALIDATION_MESSAGE, details(errors));
        }

        final ErrorMessage first = errors.getFirst();
        return ApplicationError.of(type, first.code().code(), first.message());
    }

    private static ErrorType typeOf(final List<ErrorMessage> errors) {
        if (errors.size() == 1 && errors.getFirst().code() != null) {
            final ErrorCode code = errors.getFirst().code();
            if (CustomerErrorCodes.NOT_FOUND.equals(code) || CustomerErrorCodes.ADDRESS_NOT_FOUND.equals(code)) {
                return ErrorType.NOT_FOUND;
            }
            if (CustomerErrorCodes.EMAIL_DUPLICATED.equals(code)
                || CustomerErrorCodes.ALREADY_INACTIVE.equals(code)
                || CustomerErrorCodes.INACTIVE.equals(code)
                || CustomerErrorCodes.ADDRESS_LAST_REMAINING.equals(code)) {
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
