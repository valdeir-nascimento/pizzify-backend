package com.pizzify.product.application.category.update;

import com.pizzify.product.application.common.CategoryResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record UpdateCategoryCommand(UUID id, String name) implements Command<CategoryResponse> {
}
