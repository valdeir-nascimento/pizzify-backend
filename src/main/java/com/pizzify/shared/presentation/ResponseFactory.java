package com.pizzify.shared.presentation;

import com.pizzify.shared.application.ApplicationError;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public final class ResponseFactory {

    private ResponseFactory() {
    }

    public static <T> ResponseEntity<Object> ok(Result<T> result) {
        return respond(result, HttpStatus.OK);
    }

    public static <T> ResponseEntity<Object> created(Result<T> result) {
        return respond(result, HttpStatus.CREATED);
    }

    public static <T> ResponseEntity<Object> noContent(Result<T> result) {
        return respond(result, HttpStatus.NO_CONTENT);
    }

    private static <T> ResponseEntity<Object> respond(Result<T> result, HttpStatus successStatus) {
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
