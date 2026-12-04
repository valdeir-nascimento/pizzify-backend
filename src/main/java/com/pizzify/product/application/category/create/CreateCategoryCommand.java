package com.pizzify.product.application.category.create;

import com.pizzify.product.application.common.CategoryResponse;
import com.pizzify.shared.application.Command;

public record CreateCategoryCommand(String name) implements Command<CategoryResponse> {
}
