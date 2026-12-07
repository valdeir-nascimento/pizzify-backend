package com.pizzify.product.application.category.deactivate;

import com.pizzify.product.application.common.CategoryResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record DeactivateCategoryCommand(UUID id) implements Command<CategoryResponse> {
}
