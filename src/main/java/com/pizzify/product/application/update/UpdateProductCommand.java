package com.pizzify.product.application.update;

import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.shared.application.Command;

import java.math.BigDecimal;
import java.util.UUID;

public record UpdateProductCommand(
    UUID id,
    String name,
    String description,
    UUID categoryId,
    BigDecimal price) implements Command<ProductResponse> {
}
