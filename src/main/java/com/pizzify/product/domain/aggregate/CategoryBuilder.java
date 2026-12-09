package com.pizzify.product.domain.aggregate;

import com.pizzify.product.domain.enums.CategoryStatus;

import java.time.Instant;

public final class CategoryBuilder {

    private CategoryId id;
    private String name;
    private CategoryStatus status;
    private Instant createdAt;
    private Instant updatedAt;

    CategoryBuilder() {
    }

    public CategoryBuilder id(final CategoryId id) {
        this.id = id;
        return this;
    }

    public CategoryBuilder name(final String name) {
        this.name = name;
        return this;
    }

    public CategoryBuilder status(final CategoryStatus status) {
        this.status = status;
        return this;
    }

    public CategoryBuilder createdAt(final Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public CategoryBuilder updatedAt(final Instant updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public Category build() {
        return new Category(id, name, status, createdAt, updatedAt);
    }
}
