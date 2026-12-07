package com.pizzify.product.application.category.retrieve.get;

import com.pizzify.product.application.common.CategoryResponse;
import com.pizzify.shared.application.Query;

import java.util.UUID;

public record GetCategoryByIdQuery(UUID id) implements Query<CategoryResponse> {
}
