package com.pizzify.product.application.category.reactivate;

import com.pizzify.product.application.common.CategoryResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record ReactivateCategoryCommand(UUID id) implements Command<CategoryResponse> {
}
