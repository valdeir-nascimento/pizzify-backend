package com.pizzify.product.application.common;

import com.pizzify.product.domain.aggregate.Category;

import java.time.Instant;
import java.util.UUID;

public record CategoryResponse(
    UUID id,
    String name,
    String status,
    Instant createdAt,
    Instant updatedAt) {

    public static CategoryResponse from(final Category category) {
        return new CategoryResponse(
            category.getId().getValue(),
            category.getName(),
            category.getStatus().name(),
            category.getCreatedAt(),
            category.getUpdatedAt());
    }
}
