package com.pizzify.shared.domain.validation;

import com.pizzify.shared.domain.ErrorCode;

/**
 * Reúne as regras de validação de uma entidade numa classe própria, fora do agregado.
 *
 * <p>A entidade delega a ele em {@code validate(handler)}: uma regra nova entra aqui como uma linha,
 * sem inchar o agregado nem tocar nas outras regras. As subclasses registram violações pelos
 * atalhos {@link #addError} / {@link #addErrorIf}, sem lidar com o {@link ValidationHandler} na mão.
 */
public abstract class Validator {

    private final ValidationHandler handler;

    protected Validator(final ValidationHandler handler) {
        this.handler = handler;
    }

    public abstract void validate();

    /**
     * Registra uma violação.
     */
    protected void addError(final ErrorCode code, final String message, final String field) {
        this.handler.append(ErrorMessage.of(code, message, field));
    }

    /**
     * Registra a violação apenas quando {@code invalid} for verdadeiro.
     */
    protected void addErrorIf(final boolean invalid, final ErrorCode code, final String message, final String field) {
        if (invalid) {
            addError(code, message, field);
        }
    }

    protected ValidationHandler validationHandler() {
        return this.handler;
    }
}
