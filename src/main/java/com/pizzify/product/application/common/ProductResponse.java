package com.pizzify.product.application.common;

import com.pizzify.product.domain.aggregate.Product;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProductResponse(
    UUID id,
    String name,
    String description,
    UUID categoryId,
    BigDecimal price,
    String availability,
    Instant createdAt,
    Instant updatedAt) {

    public static ProductResponse from(final Product product) {
        return new ProductResponse(
            product.getId().getValue(),
            product.getName(),
            product.getDescription(),
            product.getCategoryId().getValue(),
            product.getPrice().amount(),
            product.getAvailability().name(),
            product.getCreatedAt(),
            product.getUpdatedAt());
    }
}
