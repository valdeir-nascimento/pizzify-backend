package com.pizzify.product.application.retrieve.get;

import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetProductByIdUseCase extends QueryUseCase<GetProductByIdQuery, ProductResponse> {
}
