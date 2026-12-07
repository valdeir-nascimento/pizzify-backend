package com.pizzify.inventory.application.common;

import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.shared.application.ApplicationError;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.domain.ErrorCode;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.ValidationHandler;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class InventoryRefusals {

    private static final String VALIDATION_MESSAGE = "Dados inválidos.";

    private static final Set<ErrorCode> NOT_FOUND_CODES = Set.of(
        InventoryErrorCodes.INVENTORY_ITEM_NOT_FOUND,
        InventoryErrorCodes.INVENTORY_RECIPE_NOT_FOUND,
        InventoryErrorCodes.INVENTORY_ORDER_NOT_FOUND,
        InventoryErrorCodes.INVENTORY_CONSUMPTION_NOT_FOUND
    );

    private static final Set<ErrorCode> CONFLICT_CODES = Set.of(
        InventoryErrorCodes.INVENTORY_ITEM_NAME_DUPLICATE,
        InventoryErrorCodes.INVENTORY_CONSUMPTION_ALREADY_EXISTS
    );

    private InventoryRefusals() {
    }

    public static ApplicationError itemNotFound() {
        return notFound(InventoryErrorCodes.INVENTORY_ITEM_NOT_FOUND, "Insumo não encontrado.");
    }

    public static ApplicationError recipeNotFound() {
        return notFound(InventoryErrorCodes.INVENTORY_RECIPE_NOT_FOUND, "Ficha técnica não encontrada.");
    }

    public static ApplicationError orderNotFound() {
        return notFound(InventoryErrorCodes.INVENTORY_ORDER_NOT_FOUND, "Pedido não encontrado.");
    }

    public static ApplicationError consumptionNotFound() {
        return notFound(InventoryErrorCodes.INVENTORY_CONSUMPTION_NOT_FOUND, "Consumo do pedido não encontrado.");
    }

    public static ApplicationError consumptionAlreadyExists() {
        return ApplicationError.of(
            ErrorType.CONFLICT,
            InventoryErrorCodes.INVENTORY_CONSUMPTION_ALREADY_EXISTS.code(),
            "O pedido já teve a baixa de insumos registrada.");
    }

    private static ApplicationError notFound(final InventoryErrorCodes code, final String message) {
        return ApplicationError.of(ErrorType.NOT_FOUND, code.code(), message);
    }

    public static ApplicationError from(final ValidationHandler notification) {
        final List<ErrorMessage> errors = notification.getErrors();
        final ErrorType type = typeOf(errors);

        if (type == ErrorType.VALIDATION) {
            return new ApplicationError(
                ErrorType.VALIDATION,
                InventoryErrorCodes.INVENTORY_VALIDATION_FAILED.code(),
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
