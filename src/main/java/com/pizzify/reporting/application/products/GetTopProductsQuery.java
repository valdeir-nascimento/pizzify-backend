package com.pizzify.reporting.application.products;

import com.pizzify.reporting.application.common.TopProductsResponse;
import com.pizzify.reporting.domain.enums.ProductSortBy;
import com.pizzify.shared.application.Query;

import java.time.Instant;

public record GetTopProductsQuery(
    Instant from,
    Instant to,
    ProductSortBy sortBy,
    Integer limit
) implements Query<TopProductsResponse> {
}
