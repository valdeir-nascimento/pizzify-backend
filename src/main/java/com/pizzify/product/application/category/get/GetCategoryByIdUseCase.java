package com.pizzify.product.application.category.get;

import com.pizzify.product.application.common.CategoryResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetCategoryByIdUseCase extends QueryUseCase<GetCategoryByIdQuery, CategoryResponse> {
}
