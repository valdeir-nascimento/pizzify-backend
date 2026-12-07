package com.pizzify.product.application.reactivate;

import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record ReactivateProductCommand(UUID id) implements Command<ProductResponse> {
}
