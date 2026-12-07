package com.pizzify.reporting.application.products;

import com.pizzify.reporting.application.common.TopProductsResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetTopProductsUseCase extends QueryUseCase<GetTopProductsQuery, TopProductsResponse> {
}
