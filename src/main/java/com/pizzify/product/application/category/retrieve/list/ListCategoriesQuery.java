package com.pizzify.product.application.category.retrieve.list;

import com.pizzify.product.application.common.CategoryResponse;
import com.pizzify.product.domain.enums.CategoryStatus;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Query;

public record ListCategoriesQuery(int page, int size, CategoryStatus status)
    implements Query<PageResult<CategoryResponse>> {
}
