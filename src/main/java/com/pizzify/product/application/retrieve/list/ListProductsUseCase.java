package com.pizzify.product.application.retrieve.list;

import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.QueryUseCase;

public interface ListProductsUseCase extends QueryUseCase<ListProductsQuery, PageResult<ProductResponse>> {
}
