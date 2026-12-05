package com.pizzify.shared.domain.validation;

import java.util.List;

/**
 * Coletor de violações. As duas implementações decidem o que fazer com cada violação: o
 * {@code Notification} acumula; o {@code ThrowsValidationHandler} recusa na hora.
 */
public interface ValidationHandler {

    ValidationHandler append(ErrorMessage error);

    ValidationHandler append(ValidationHandler handler);

    <T> T validate(Validation<T> validation);

    List<ErrorMessage> getErrors();

    default boolean hasErrors() {
        return getErrors() != null && !getErrors().isEmpty();
    }

    default ErrorMessage firstError() {
        return hasErrors() ? getErrors().getFirst() : null;
    }

    /**
     * Um trecho que produz um valor e pode recusar. Permite ao handler executar a construção de um
     * objeto de valor (que recusa por exceção) e tratar a recusa do seu jeito.
     */
    interface Validation<T> {
        T validate();
    }
}
