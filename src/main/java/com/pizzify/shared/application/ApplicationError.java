package com.pizzify.shared.application;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public record ApplicationError(
    ErrorType type,
    String code,
    String message,
    Map<String, String> details
) {

    public ApplicationError {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(message, "message");
        details = orderedCopyOf(details);
    }

    /**
     * Copia imutavel que preserva a ordem e recusa campo ou mensagem nulos.
     *
     * <p>{@code Map.copyOf} recusava os nulos, mas embaralhava, a cada subida da JVM, a ordem dos
     * campos que o dominio montou — e essa e a ordem do formulario que a pessoa esta lendo.
     */
    private static Map<String, String> orderedCopyOf(final Map<String, String> details) {
        final Map<String, String> copy = new LinkedHashMap<>();
            Objects.requireNonNull(details, "details").forEach((field, message) -> copy.put(
            Objects.requireNonNull(field, "details field"),
            Objects.requireNonNull(message, "details message"))
        );
        return Collections.unmodifiableMap(copy);
    }

    public static ApplicationError of(
        final ErrorType type,
        final String code,
        final String message
    ) {
        return new ApplicationError(type, code, message, Map.of());
    }
}
