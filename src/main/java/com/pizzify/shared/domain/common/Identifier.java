package com.pizzify.shared.domain.common;

/**
 * Identificador de uma entidade. Abstração sobre o tipo do id (UUID, Long, ...), para que o
 * domínio fale em termos de {@code CustomerId}, e não do tipo primitivo subjacente.
 *
 * @param <T> tipo do valor do identificador
 */
public abstract class Identifier<T> extends ValueObject {

    public abstract T getValue();
}
