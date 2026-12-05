package com.pizzify.product.application.common;

import com.pizzify.product.domain.enums.CatalogErrorCodes;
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
 * Traduz as recusas do domínio Catálogo em {@link ApplicationError}, no limite da aplicação —
 * espelhando {@code CustomerRefusals}.
 *
 * <p>Conflito/não-encontrado (erro único) preservam o código específico; validações (um ou mais
 * erros de campo) viram o código de topo {@code catalog.validation_failed} com o detalhe por campo.
 */
public final class CatalogRefusals {

    private static final String VALIDATION_MESSAGE = "Dados inválidos.";

    private static final Set<ErrorCode> NOT_FOUND_CODES = Set.of(
        CatalogErrorCodes.CATEGORY_NOT_FOUND, CatalogErrorCodes.PRODUCT_NOT_FOUND);

    private static final Set<ErrorCode> CONFLICT_CODES = Set.of(
        CatalogErrorCodes.CATEGORY_NAME_DUPLICATED,
        CatalogErrorCodes.CATEGORY_ALREADY_INACTIVE,
        CatalogErrorCodes.CATEGORY_ALREADY_ACTIVE,
        CatalogErrorCodes.CATEGORY_HAS_PRODUCTS,
        CatalogErrorCodes.PRODUCT_NAME_DUPLICATED,
        CatalogErrorCodes.PRODUCT_ALREADY_UNAVAILABLE,
        CatalogErrorCodes.PRODUCT_ALREADY_AVAILABLE);

    private CatalogRefusals() {
    }

    public static ApplicationError categoryNotFound() {
        return ApplicationError.of(
            ErrorType.NOT_FOUND, CatalogErrorCodes.CATEGORY_NOT_FOUND.code(), "Categoria não encontrada.");
    }

    public static ApplicationError productNotFound() {
        return ApplicationError.of(
            ErrorType.NOT_FOUND, CatalogErrorCodes.PRODUCT_NOT_FOUND.code(), "Produto não encontrado.");
    }

    public static ApplicationError from(final ValidationHandler notification) {
        final List<ErrorMessage> errors = notification.getErrors();
        final ErrorType type = typeOf(errors);

        if (type == ErrorType.VALIDATION) {
            return new ApplicationError(
                ErrorType.VALIDATION, CatalogErrorCodes.VALIDATION_FAILED.code(), VALIDATION_MESSAGE, details(errors));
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
