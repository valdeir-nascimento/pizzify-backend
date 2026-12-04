package com.pizzify.shared.domain.common;

/**
 * Raiz de agregado: a entidade que é o ponto de entrada do agregado e a fronteira de consistência.
 * O repositório opera sobre a raiz; as demais entidades do agregado só se alcançam por ela.
 *
 * @param <ID> tipo do identificador da raiz
 */
public abstract class AggregateRoot<ID extends Identifier<?>> extends Entity<ID> {

    protected AggregateRoot(final ID id) {
        super(id);
    }
}
