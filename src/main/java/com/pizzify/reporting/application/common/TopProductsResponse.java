package com.pizzify.reporting.application.common;

import com.pizzify.reporting.domain.enums.ProductSortBy;
import com.pizzify.reporting.domain.report.ProductRanking;
import com.pizzify.reporting.domain.report.ProductSales;
import com.pizzify.reporting.domain.valueobject.Period;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TopProductsResponse(
    Instant from,
    Instant to,
    String sortBy,
    Integer limit,
    List<ProductSalesResponse> items
) {

    public record ProductSalesResponse(
        UUID productId,
        String productName,
        long totalQuantity,
        BigDecimal totalRevenue
    ) {
    }

    public static TopProductsResponse from(
        final Period period,
        final ProductSortBy sortBy,
        final Integer limit,
        final ProductRanking ranking
    ) {
        final List<ProductSalesResponse> items = ranking.items().stream()
            .map(TopProductsResponse::toResponse)
            .toList();
        return new TopProductsResponse(
            period.startsAt(),
            period.endsAt(),
            sortBy.name().toLowerCase(),
            limit,
            items);
    }

    private static ProductSalesResponse toResponse(final ProductSales item) {
        return new ProductSalesResponse(
            item.productId(),
            item.productName(),
            item.totalQuantity(),
            item.totalRevenue().amount());
    }
}
