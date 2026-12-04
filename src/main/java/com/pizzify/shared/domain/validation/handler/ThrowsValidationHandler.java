package com.pizzify.shared.domain.validation.handler;

import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.ValidationHandler;

import java.util.List;

/**
 * Handler que recusa na hora: a primeira violação vira uma {@link DomainException}. Para validações
 * isoladas, em que não há o que acumular.
 */
public class ThrowsValidationHandler implements ValidationHandler {

    @Override
    public ValidationHandler append(final ErrorMessage error) {
        throw DomainException.with(error);
    }

    @Override
    public ValidationHandler append(final ValidationHandler handler) {
        throw DomainException.with(handler.getErrors());
    }

    @Override
    public <T> T validate(final Validation<T> validation) {
        return validation.validate();
    }

    @Override
    public List<ErrorMessage> getErrors() {
        return List.of();
    }
}
