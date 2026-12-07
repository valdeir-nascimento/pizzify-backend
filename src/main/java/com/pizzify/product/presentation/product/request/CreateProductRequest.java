package com.pizzify.product.presentation.product.request;

import com.pizzify.product.application.create.CreateProductCommand;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateProductRequest(
    String name,
    String description,
    UUID categoryId,
    BigDecimal price) {

    public CreateProductCommand from() {
        return new CreateProductCommand(name, description, categoryId, price);
    }
}
