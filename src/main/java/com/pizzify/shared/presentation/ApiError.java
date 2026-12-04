package com.pizzify.shared.presentation;

import com.pizzify.shared.application.ApplicationError;

import java.util.List;
import java.util.Map;

/**
 * Formato de erro padrão da API do Pizzify, compartilhado por todos os contextos.
 */
public record ApiError(List<ErrorItem> errors) {

    public record ErrorItem(String code, String message, String field) {
    }

    public static ApiError from(ApplicationError error) {
        Map<String, String> details = error.details();
        if (details.isEmpty()) {
            return new ApiError(List.of(new ErrorItem(error.code(), error.message(), null)));
        }
        List<ErrorItem> items = details.entrySet().stream()
            .map(entry -> new ErrorItem(error.code(), entry.getValue(), entry.getKey()))
            .toList();
        return new ApiError(items);
    }

    public static ApiError of(String code, String message) {
        return new ApiError(List.of(new ErrorItem(code, message, null)));
    }
}
