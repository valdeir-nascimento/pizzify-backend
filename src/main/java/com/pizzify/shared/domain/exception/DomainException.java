package com.pizzify.shared.domain.exception;

import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.List;

/**
 * Recusa de domínio: viola uma invariante ou regra de negócio, carregando as violações.
 *
 * <p>O domínio nunca usa Result: lança esta exceção, e a camada de aplicação a traduz para um
 * Failure no próprio limite dela.
 */
public class DomainException extends NoStacktraceException {

    protected final transient List<ErrorMessage> errors;

    protected DomainException(final String message, final List<ErrorMessage> errors) {
        super(message);
        this.errors = errors;
    }

    public static DomainException with(final ErrorMessage error) {
        return new DomainException(error.message(), List.of(error));
    }

    public static DomainException with(final List<ErrorMessage> errors) {
        return new DomainException(messageOf(errors), List.copyOf(errors));
    }

    public List<ErrorMessage> getErrors() {
        return errors;
    }

    private static String messageOf(final List<ErrorMessage> errors) {
        return errors.isEmpty() ? "" : errors.getFirst().message();
    }
}
