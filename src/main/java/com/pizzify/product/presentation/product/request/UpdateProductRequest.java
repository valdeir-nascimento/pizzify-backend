package com.pizzify.product.presentation.product.request;

import com.pizzify.product.application.update.UpdateProductCommand;

import java.math.BigDecimal;
import java.util.UUID;

public record UpdateProductRequest(
    String name,
    String description,
    UUID categoryId,
    BigDecimal price) {

    public UpdateProductCommand from(final UUID id) {
        return new UpdateProductCommand(id, name, description, categoryId, price);
    }
}
