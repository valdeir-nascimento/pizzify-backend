package com.pizzify.product.application.retrieve.list;

import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.product.domain.enums.ProductAvailability;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Query;

import java.util.UUID;

/**
 * Listagem paginada de produtos. {@code categoryId}/{@code availability} são opcionais ({@code null} = todos).
 */
public record ListProductsQuery(int page, int size, UUID categoryId, ProductAvailability availability)
    implements Query<PageResult<ProductResponse>> {
}
