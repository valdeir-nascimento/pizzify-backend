package com.pizzify.reporting.domain;

import com.pizzify.reporting.domain.enums.ProductSortBy;
import com.pizzify.reporting.domain.report.ProductRanking;
import com.pizzify.reporting.domain.report.ProductSales;
import com.pizzify.reporting.domain.service.ProductRankingCalculator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static com.pizzify.reporting.support.ReportingTestData.anOrderSales;
import static com.pizzify.reporting.support.ReportingTestData.line;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ProductRankingCalculator")
class ProductRankingCalculatorTest {

    private static final UUID PRODUCT_A = UUID.randomUUID();
    private static final UUID PRODUCT_B = UUID.randomUUID();

    private final ProductRankingCalculator calculator = new ProductRankingCalculator();

    @Test
    @DisplayName("Aggregates quantity and revenue per product across orders")
    void givenOrders_whenCalculating_thenAggregatesPerProduct() {
        final ProductRanking ranking = calculator.calculate(
            List.of(
                anOrderSales().withItems(
                    line(PRODUCT_A, "Margherita", 2, "80.00"),
                    line(PRODUCT_B, "Coca", 1, "10.00")).build(),
                anOrderSales().withItem(line(PRODUCT_A, "Margherita", 1, "40.00")).build()),
            ProductSortBy.QUANTITY, null);

        assertThat(ranking.items()).hasSize(2);
        final ProductSales top = ranking.items().getFirst();
        assertThat(top.productId()).isEqualTo(PRODUCT_A);
        assertThat(top.totalQuantity()).isEqualTo(3);
        assertThat(top.totalRevenue().amount()).isEqualByComparingTo("120.00");
    }

    @Test
    @DisplayName("Excludes items of cancelled orders")
    void givenCancelledOrder_whenCalculating_thenItsItemsExcluded() {
        final ProductRanking ranking = calculator.calculate(
            List.of(
                anOrderSales().withItem(line(PRODUCT_A, "Margherita", 1, "40.00")).build(),
                anOrderSales().cancelled().withItem(line(PRODUCT_B, "Coca", 9, "90.00")).build()),
            ProductSortBy.QUANTITY, null);

        assertThat(ranking.items()).hasSize(1);
        assertThat(ranking.items().getFirst().productId()).isEqualTo(PRODUCT_A);
    }

    @Test
    @DisplayName("Sorts by quantity descending by default")
    void givenMixedVolumes_whenSortingByQuantity_thenDescending() {
        final ProductRanking ranking = calculator.calculate(
            List.of(anOrderSales().withItems(
                line(PRODUCT_A, "Margherita", 2, "20.00"),
                line(PRODUCT_B, "Coca", 5, "10.00")).build()),
            ProductSortBy.QUANTITY, null);

        assertThat(ranking.items()).extracting(ProductSales::productId)
            .containsExactly(PRODUCT_B, PRODUCT_A);
    }

    @Test
    @DisplayName("Sorts by revenue descending when requested")
    void givenMixedRevenues_whenSortingByRevenue_thenDescending() {
        final ProductRanking ranking = calculator.calculate(
            List.of(anOrderSales().withItems(
                line(PRODUCT_A, "Margherita", 2, "200.00"),
                line(PRODUCT_B, "Coca", 5, "50.00")).build()),
            ProductSortBy.REVENUE, null);

        assertThat(ranking.items()).extracting(ProductSales::productId)
            .containsExactly(PRODUCT_A, PRODUCT_B);
    }

    @Test
    @DisplayName("Applies the top-N limit")
    void givenLimit_whenCalculating_thenTruncatesToTopN() {
        final ProductRanking ranking = calculator.calculate(
            List.of(anOrderSales().withItems(
                line(PRODUCT_A, "Margherita", 3, "120.00"),
                line(PRODUCT_B, "Coca", 1, "10.00")).build()),
            ProductSortBy.QUANTITY, 1);

        assertThat(ranking.items()).hasSize(1);
        assertThat(ranking.items().getFirst().productId()).isEqualTo(PRODUCT_A);
    }

    @Test
    @DisplayName("Breaks ties deterministically by product name when quantity and revenue tie")
    void givenTie_whenSorting_thenTieBrokenByName() {
        final UUID zeta = UUID.randomUUID();
        final UUID alpha = UUID.randomUUID();

        final ProductRanking ranking = calculator.calculate(
            List.of(anOrderSales().withItems(
                line(zeta, "Zeta", 2, "20.00"),
                line(alpha, "Alpha", 2, "20.00")).build()),
            ProductSortBy.QUANTITY, null);

        assertThat(ranking.items()).extracting(ProductSales::productName)
            .containsExactly("Alpha", "Zeta");
    }

    @Test
    @DisplayName("Null sort criterion defaults to quantity")
    void givenNullSortBy_whenCalculating_thenDefaultsToQuantity() {
        final ProductRanking ranking = calculator.calculate(
            List.of(anOrderSales().withItems(
                line(PRODUCT_A, "Margherita", 1, "90.00"),
                line(PRODUCT_B, "Coca", 4, "10.00")).build()),
            null, null);

        assertThat(ranking.items()).extracting(ProductSales::productId)
            .containsExactly(PRODUCT_B, PRODUCT_A);
    }
}
