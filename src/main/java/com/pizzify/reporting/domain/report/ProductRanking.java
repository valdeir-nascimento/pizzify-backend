package com.pizzify.reporting.domain.report;

import java.util.List;

public record ProductRanking(List<ProductSales> items) {
    public static ProductRanking of(final List<ProductSales> items) {
        return new ProductRanking(List.copyOf(items));
    }
}
