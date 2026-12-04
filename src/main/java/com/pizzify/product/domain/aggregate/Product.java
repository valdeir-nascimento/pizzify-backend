package com.pizzify.product.domain.aggregate;

import com.pizzify.product.domain.enums.CatalogErrorCodes;
import com.pizzify.product.domain.enums.ProductAvailability;
import com.pizzify.product.domain.validator.ProductValidator;
import com.pizzify.product.domain.valueobject.Price;
import com.pizzify.shared.domain.common.AggregateRoot;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.exception.NotificationException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.handler.Notification;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Produto do cardápio: item ofertado ao cliente, associado a uma categoria, com preço positivo e
 * disponibilidade reversível (disponível/indisponível). Aggregate Root do catálogo.
 */
public final class Product extends AggregateRoot<ProductId> {

    private String name;
    private String description;
    private CategoryId categoryId;
    private Price price;
    private ProductAvailability availability;
    private final Instant createdAt;
    private Instant updatedAt;

    /** Indica que o agregado nasceu nesta operação e ainda não foi persistido (não é dado de negócio). */
    private final boolean isNew;

    private Product(
        final ProductId id,
        final String name,
        final String description,
        final CategoryId categoryId,
        final Price price,
        final ProductAvailability availability,
        final Instant createdAt,
        final Instant updatedAt,
        final boolean isNew
    ) {
        super(id);
        this.name = name;
        this.description = description;
        this.categoryId = categoryId;
        this.price = price;
        this.availability = availability;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.isNew = isNew;
    }

    /**
     * Cria um produto disponível e válido a partir dos dados brutos; acumula as violações de todos os
     * campos (nome, descrição, categoria, preço) num único {@link Notification}.
     *
     * @throws DomainException quando algum campo é inválido.
     */
    public static Product create(
        final String name,
        final String description,
        final CategoryId categoryId,
        final BigDecimal rawPrice
    ) {
        final Notification notification = Notification.create();
        final Price price = notification.validate(() -> Price.of(rawPrice));
        final Instant now = Instant.now();

        final Product product = new Product(
            ProductId.newId(),
            trimmed(name),
            normalizeDescription(description),
            categoryId,
            price,
            ProductAvailability.AVAILABLE,
            now,
            now,
            true
        );

        product.validate(notification);
        throwIfInvalid(notification);
        return product;
    }

    public static Product reconstitute(
        final ProductId id,
        final String name,
        final String description,
        final CategoryId categoryId,
        final Price price,
        final ProductAvailability availability,
        final Instant createdAt,
        final Instant updatedAt
    ) {
        return new Product(id, name, description, categoryId, price, availability, createdAt, updatedAt, false);
    }

    /**
     * Atualiza nome, descrição, categoria e preço, revalidando (mesmas regras da criação).
     *
     * @throws DomainException quando algum campo é inválido.
     */
    public void update(
        final String name,
        final String description,
        final CategoryId categoryId,
        final BigDecimal rawPrice
    ) {
        final Notification notification = Notification.create();
        final Price newPrice = notification.validate(() -> Price.of(rawPrice));

        this.name = trimmed(name);
        this.description = normalizeDescription(description);
        this.categoryId = categoryId;
        this.price = newPrice;
        this.updatedAt = Instant.now();

        validate(notification);
        throwIfInvalid(notification);
    }

    /**
     * Torna o produto indisponível.
     *
     * @throws DomainException quando já está indisponível.
     */
    public void deactivate() {
        if (this.availability == ProductAvailability.UNAVAILABLE) {
            throw DomainException.with(ErrorMessage.of(
                CatalogErrorCodes.PRODUCT_ALREADY_UNAVAILABLE, "Produto já está indisponível."));
        }
        this.availability = ProductAvailability.UNAVAILABLE;
        this.updatedAt = Instant.now();
    }

    /**
     * Torna o produto disponível.
     *
     * @throws DomainException quando já está disponível.
     */
    public void reactivate() {
        if (this.availability == ProductAvailability.AVAILABLE) {
            throw DomainException.with(ErrorMessage.of(
                CatalogErrorCodes.PRODUCT_ALREADY_AVAILABLE, "Produto já está disponível."));
        }
        this.availability = ProductAvailability.AVAILABLE;
        this.updatedAt = Instant.now();
    }

    @Override
    public void validate(final ValidationHandler handler) {
        new ProductValidator(this, handler).validate();
    }

    private static void throwIfInvalid(final Notification notification) {
        if (notification.hasErrors()) {
            throw NotificationException.with(notification.getErrors());
        }
    }

    private static String trimmed(final String value) {
        return value == null ? null : value.trim();
    }

    /** Descrição é opcional: em branco vira {@code null}; caso contrário, aparada. */
    private static String normalizeDescription(final String value) {
        if (value == null) {
            return null;
        }
        final String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public CategoryId getCategoryId() {
        return categoryId;
    }

    public Price getPrice() {
        return price;
    }

    public ProductAvailability getAvailability() {
        return availability;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public boolean isNew() {
        return isNew;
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
