package com.pizzify.shared.presentation;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleBeanValidation(MethodArgumentNotValidException ex) {
        final List<ProblemDetails.Violation> violations = new ArrayList<>();
        for (final FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            violations.add(new ProblemDetails.Violation(fieldError.getField(), fieldError.getDefaultMessage()));
        }
        for (final ObjectError globalError : ex.getBindingResult().getGlobalErrors()) {
            violations.add(new ProblemDetails.Violation(null, globalError.getDefaultMessage()));
        }

        final HttpStatus status = HttpStatus.UNPROCESSABLE_ENTITY;
        final String code = contextOf(ex.getParameter().getParameterType()) + ".validation_failed";
        return ResponseEntity.status(status)
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(ProblemDetails.validation(status, code, "Dados inválidos.", violations));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Object> handleUnreadable(HttpMessageNotReadableException ex) {
        return problem(HttpStatus.BAD_REQUEST, "request.malformed",
            "Corpo da requisição inválido ou ausente.");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Object> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return problem(HttpStatus.BAD_REQUEST, "request.parameter.invalid",
            "Parâmetro inválido: " + ex.getName() + ".");
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<Object> handleOptimisticLock(ObjectOptimisticLockingFailureException ex) {
        return problem(HttpStatus.CONFLICT, "concurrent_modification",
            "O registro foi modificado por outra operação. Recarregue os dados e tente novamente.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpected(Exception ex) {
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "internal.error", "Erro interno inesperado.");
    }

    private static ResponseEntity<Object> problem(final HttpStatus status, final String code, final String detail) {
        return ResponseEntity.status(status)
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(ProblemDetails.of(status, code, detail));
    }

    private static String contextOf(final Class<?> type) {
        final String prefix = "com.pizzify.";
        final String pkg = type.getPackageName();
        if (pkg.startsWith(prefix)) {
            final String rest = pkg.substring(prefix.length());
            final int dot = rest.indexOf('.');
            return dot < 0 ? rest : rest.substring(0, dot);
        }
        return "request";
    }
}
