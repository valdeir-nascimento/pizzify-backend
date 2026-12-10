package com.pizzify.shared.presentation;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.pizzify.shared.application.ApplicationError;
import org.springframework.http.HttpStatus;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.Map;

/**
 * Fábrica do corpo de erro da API. Estrutura: {@code path, status, title, detail, errors}
 * (sem os campos {@code type}/{@code instance}; {@code errors} só aparece em validações).
 */
public final class ProblemDetails {

    private ProblemDetails() {
    }

    public record Violation(String field, String message) {
    }

    /** Corpo de erro serializado para o cliente. {@code errors} omitido quando vazio. */
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public record ErrorResponse(
        String path,
        int status,
        String title,
        String detail,
        List<Violation> errors) {
    }

    public static ErrorResponse from(final ApplicationError error, final HttpStatus status) {
        return build(status, error.message(), toViolations(error.details()), currentPath());
    }

    public static ErrorResponse of(final HttpStatus status, final String detail) {
        return build(status, detail, List.of(), currentPath());
    }

    /**
     * Variante com {@code path} explícito, para a camada de segurança (os handlers de 401/403 rodam
     * em filtros, antes do DispatcherServlet, quando o path ainda não está no contexto da requisição).
     */
    public static ErrorResponse of(final HttpStatus status, final String detail, final String path) {
        return build(status, detail, List.of(), path);
    }

    public static ErrorResponse validation(final HttpStatus status, final String detail,
                                           final List<Violation> violations) {
        return build(status, detail, violations, currentPath());
    }

    private static ErrorResponse build(final HttpStatus status, final String detail,
                                       final List<Violation> violations, final String path) {
        return new ErrorResponse(
            path,
            status.value(),
            status.getReasonPhrase(),
            detail,
            violations.isEmpty() ? List.of() : List.copyOf(violations));
    }

    private static List<Violation> toViolations(final Map<String, String> details) {
        if (details.isEmpty()) {
            return List.of();
        }
        return details.entrySet().stream()
            .map(entry -> new Violation(entry.getKey(), entry.getValue()))
            .toList();
    }

    private static String currentPath() {
        final RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (attrs instanceof ServletRequestAttributes servletAttrs) {
            return servletAttrs.getRequest().getRequestURI();
        }
        return null;
    }
}
