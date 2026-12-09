package com.pizzify.shared.presentation;

import com.pizzify.shared.application.ApplicationError;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.net.URI;
import java.util.List;
import java.util.Map;

public final class ProblemDetails {

    private static final String TYPE_PREFIX = "/problems/";

    private ProblemDetails() {
    }

    public record Violation(String field, String message) {
    }

    public static ProblemDetail from(final ApplicationError error, final HttpStatus status) {
        final ProblemDetail problem = base(status, error.code(), error.message());

        final Map<String, String> details = error.details();
        if (!details.isEmpty()) {
            final List<Violation> violations = details.entrySet().stream()
                .map(entry -> new Violation(entry.getKey(), entry.getValue()))
                .toList();
            problem.setProperty("errors", violations);
        }
        return problem;
    }

    public static ProblemDetail of(final HttpStatus status, final String code, final String detail) {
        return base(status, code, detail);
    }

    public static ProblemDetail validation(
        final HttpStatus status, 
        final String code, 
        final String detail,
        final List<Violation> violations
    ) {
        final ProblemDetail problem = base(status, code, detail);
        if (!violations.isEmpty()) {
            problem.setProperty("errors", violations);
        }
        return problem;
    }

    private static ProblemDetail base(final HttpStatus status, final String code, final String detail) {
        final ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(status.getReasonPhrase());
        problem.setType(typeFor(code));
        return problem;
    }

    private static URI typeFor(final String code) {
        final int firstDot = code.indexOf('.');
        final String path;
        if (firstDot < 0) {
            path = code.replace('_', '-');
        } else {
            final String context = code.substring(0, firstDot);
            final String rest = code.substring(firstDot + 1).replace('.', '-').replace('_', '-');
            path = context + "/" + rest;
        }
        return URI.create(TYPE_PREFIX + path);
    }
}
