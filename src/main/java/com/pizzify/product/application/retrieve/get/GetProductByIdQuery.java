package com.pizzify.product.application.retrieve.get;

import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.shared.application.Query;

import java.util.UUID;

public record GetProductByIdQuery(UUID id) implements Query<ProductResponse> {
}
