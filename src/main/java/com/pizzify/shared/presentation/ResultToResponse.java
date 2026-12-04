package com.pizzify.shared.presentation;

import com.pizzify.shared.application.ApplicationError;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Traduz um {@link Result} da camada de aplicação em {@link ResponseEntity} HTTP.
 *
 * <p>Utilitário genérico, compartilhado por todos os contextos (Clientes, Produtos, ...): opera
 * apenas sobre os tipos de {@code shared.application} ({@code Result}/{@code ApplicationError}/
 * {@code ErrorType}), sem conhecer nenhum domínio específico. Por isso vive em {@code shared}.
 */
public final class ResultToResponse {

    private ResultToResponse() {
    }

    public static <T> ResponseEntity<Object> toResponse(Result<T> result, HttpStatus successStatus) {
        if (result.isSuccess()) {
            T value = result.value();
            if (value == null) {
                return ResponseEntity.status(successStatus).build();
            }
            return ResponseEntity.status(successStatus).body(value);
        }
        ApplicationError error = result.error();
        return ResponseEntity.status(mapStatus(error.type())).body(ApiError.from(error));
    }

    private static HttpStatus mapStatus(ErrorType type) {
        return switch (type) {
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT -> HttpStatus.CONFLICT;
            case UNAUTHENTICATED -> HttpStatus.UNAUTHORIZED;
            case FORBIDDEN -> HttpStatus.FORBIDDEN;
            case DEPENDENCY_UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;
            case VALIDATION, BUSINESS_RULE -> HttpStatus.UNPROCESSABLE_ENTITY;
        };
    }
}
