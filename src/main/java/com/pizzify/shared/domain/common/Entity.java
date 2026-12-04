package com.pizzify.shared.domain.common;

import com.pizzify.shared.domain.validation.ValidationHandler;

import java.util.Objects;

/**
 * Entidade de domínio: tem identidade própria e sabe se autovalidar.
 *
 * <p>A igualdade é por identificador, nunca por valor dos campos: dois carregamentos da mesma
 * entidade são a mesma entidade, ainda que um esteja desatualizado. As subclasses declaram suas
 * regras em {@link #validate(ValidationHandler)}, delegando a um {@code Validator} próprio.
 *
 * @param <ID> tipo do identificador da entidade
 */
public abstract class Entity<ID extends Identifier<?>> {

    protected final ID id;

    protected Entity(final ID id) {
        this.id = Objects.requireNonNull(id, "id");
    }

    public abstract void validate(ValidationHandler handler);

    public ID getId() {
        return id;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final Entity<?> entity = (Entity<?>) o;
        return getId().equals(entity.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}
