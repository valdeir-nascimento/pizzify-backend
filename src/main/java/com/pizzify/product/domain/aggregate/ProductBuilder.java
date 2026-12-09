package com.pizzify.product.domain.aggregate;

import com.pizzify.product.domain.enums.ProductAvailability;
import com.pizzify.product.domain.valueobject.Price;

import java.time.Instant;

public final class ProductBuilder {

    private ProductId id;
    private String name;
    private String description;
    private CategoryId categoryId;
    private Price price;
    private ProductAvailability availability;
    private Instant createdAt;
    private Instant updatedAt;

    ProductBuilder() {
    }

    public ProductBuilder id(final ProductId id) {
        this.id = id;
        return this;
    }

    public ProductBuilder name(final String name) {
        this.name = name;
        return this;
    }

    public ProductBuilder description(final String description) {
        this.description = description;
        return this;
    }

    public ProductBuilder categoryId(final CategoryId categoryId) {
        this.categoryId = categoryId;
        return this;
    }

    public ProductBuilder price(final Price price) {
        this.price = price;
        return this;
    }

    public ProductBuilder availability(final ProductAvailability availability) {
        this.availability = availability;
        return this;
    }

    public ProductBuilder createdAt(final Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public ProductBuilder updatedAt(final Instant updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public Product build() {
        return new Product(
            id,
            name,
            description,
            categoryId,
            price,
            availability,
            createdAt,
            updatedAt
        );
    }
}
