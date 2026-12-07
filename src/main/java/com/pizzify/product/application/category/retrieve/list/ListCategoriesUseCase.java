package com.pizzify.product.application.category.retrieve.list;

import com.pizzify.product.application.common.CategoryResponse;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.QueryUseCase;

public interface ListCategoriesUseCase extends QueryUseCase<ListCategoriesQuery, PageResult<CategoryResponse>> {
}
