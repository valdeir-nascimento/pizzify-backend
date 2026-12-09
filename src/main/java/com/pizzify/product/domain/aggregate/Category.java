package com.pizzify.product.domain.aggregate;

import com.pizzify.product.domain.enums.CatalogErrorCodes;
import com.pizzify.product.domain.enums.CategoryStatus;
import com.pizzify.product.domain.validator.CategoryValidator;
import com.pizzify.shared.domain.common.AggregateRoot;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.exception.NotificationException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.handler.Notification;

import java.time.Instant;
import java.util.Objects;

/**
 * Categoria do cardápio: recurso configurável com identidade própria e ciclo de vida reversível
 * (ativa/inativa). Aggregate Root do catálogo.
 */
public final class Category extends AggregateRoot<CategoryId> {

    private String name;
    private CategoryStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    Category(
        final CategoryId id,
        final String name,
        final CategoryStatus status,
        final Instant createdAt,
        final Instant updatedAt
    ) {
        super(id);
        this.name = name;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Cria uma categoria ativa e válida a partir do nome bruto.
     *
     * @throws DomainException quando o nome é inválido.
     */
    public static Category create(final String name) {
        final Notification notification = Notification.create();
        final Instant now = Instant.now();
        final Category category = Category.builder()
            .id(CategoryId.newId())
            .name(trimmed(name))
            .status(CategoryStatus.ACTIVE)
            .createdAt(now)
            .updatedAt(now)
            .build();
        category.validate(notification);
        throwIfInvalid(notification);
        return category;
    }

    /**
     * Ponto único de montagem do agregado, via {@link CategoryBuilder}. O {@code build()} reconstitui
     * sem validar (confia nos dados); as fábricas de negócio ({@link #create}) montam por aqui e então
     * validam.
     */
    public static CategoryBuilder builder() {
        return new CategoryBuilder();
    }

    /**
     * Atualiza o nome da categoria, revalidando (mesma regra da criação).
     *
     * @throws DomainException quando o nome é inválido.
     */
    public void update(final String name) {
        final Notification notification = Notification.create();
        this.name = trimmed(name);
        this.updatedAt = Instant.now();
        validate(notification);
        throwIfInvalid(notification);
    }

    /**
     * Desativa a categoria (remoção lógica).
     *
     * @throws DomainException quando já está inativa.
     */
    public void deactivate() {
        if (this.status == CategoryStatus.INACTIVE) {
            throw DomainException.with(ErrorMessage.of(
                CatalogErrorCodes.CATEGORY_ALREADY_INACTIVE, "Categoria já está inativa."));
        }
        this.status = CategoryStatus.INACTIVE;
        this.updatedAt = Instant.now();
    }

    /**
     * Reativa a categoria.
     *
     * @throws DomainException quando já está ativa.
     */
    public void reactivate() {
        if (this.status == CategoryStatus.ACTIVE) {
            throw DomainException.with(ErrorMessage.of(CatalogErrorCodes.CATEGORY_ALREADY_ACTIVE, "Categoria já está ativa."));
        }
        this.status = CategoryStatus.ACTIVE;
        this.updatedAt = Instant.now();
    }

    @Override
    public void validate(final ValidationHandler handler) {
        new CategoryValidator(this, handler).validate();
    }

    private static void throwIfInvalid(final Notification notification) {
        if (notification.hasErrors()) {
            throw NotificationException.with(notification.getErrors());
        }
    }

    private static String trimmed(final String value) {
        return value == null ? null : value.trim();
    }

    public String getName() {
        return name;
    }

    public CategoryStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public boolean equals(final Object o) {
        return super.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}
