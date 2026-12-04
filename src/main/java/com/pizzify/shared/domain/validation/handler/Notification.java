package com.pizzify.shared.domain.validation.handler;

import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.ValidationHandler;

import java.util.ArrayList;
import java.util.List;

public class Notification implements ValidationHandler {

    private final List<ErrorMessage> errors;

    private Notification(final List<ErrorMessage> errors) {
        this.errors = errors;
    }

    public static Notification create() {
        return new Notification(new ArrayList<>());
    }

    public static Notification create(final ErrorMessage error) {
        return new Notification(new ArrayList<>()).append(error);
    }

    @Override
    public Notification append(final ErrorMessage error) {
        this.errors.add(error);
        return this;
    }

    @Override
    public Notification append(final ValidationHandler handler) {
        this.errors.addAll(handler.getErrors());
        return this;
    }

    @Override
    public <T> T validate(final Validation<T> validation) {
        try {
            return validation.validate();
        } catch (final DomainException ex) {
            this.errors.addAll(ex.getErrors());
            return null;
        }
    }

    @Override
    public List<ErrorMessage> getErrors() {
        return this.errors;
    }
}
