package com.pizzify.product.application.deactivate;

import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record DeactivateProductCommand(UUID id) implements Command<ProductResponse> {
}
