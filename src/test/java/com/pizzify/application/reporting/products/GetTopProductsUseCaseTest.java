package com.pizzify.application.reporting.products;

import com.pizzify.reporting.application.common.TopProductsResponse;
import com.pizzify.reporting.application.products.GetTopProductsQuery;
import com.pizzify.reporting.application.products.GetTopProductsUseCaseImpl;
import com.pizzify.reporting.domain.enums.ProductSortBy;
import com.pizzify.reporting.domain.gateway.OrderSalesGateway;
import com.pizzify.reporting.domain.service.ProductRankingCalculator;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static com.pizzify.reporting.support.ReportingTestData.anOrderSales;
import static com.pizzify.reporting.support.ReportingTestData.line;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetTopProductsUseCase")
class GetTopProductsUseCaseTest {

    private static final Instant FROM = Instant.parse("2026-12-01T00:00:00Z");
    private static final Instant TO = Instant.parse("2026-12-31T23:59:59Z");

    @Mock
    OrderSalesGateway orderSalesGateway;

    GetTopProductsUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetTopProductsUseCaseImpl(orderSalesGateway, new ProductRankingCalculator());
    }

    @Test
    @DisplayName("Returns the ranking and echoes the applied criterion and limit")
    void givenValidPeriod_whenExecuting_thenReturnsRanking() {
        when(orderSalesGateway.findSales(any())).thenReturn(List.of(
            anOrderSales().withItems(
                line("Margherita", 3, "120.00"),
                line("Coca", 1, "10.00")).build()));

        final Result<TopProductsResponse> result =
            useCase.execute(new GetTopProductsQuery(FROM, TO, ProductSortBy.REVENUE, 1));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().sortBy()).isEqualTo("revenue");
        assertThat(result.value().limit()).isEqualTo(1);
        assertThat(result.value().items()).hasSize(1);
        assertThat(result.value().items().getFirst().productName()).isEqualTo("Margherita");
    }

    @Test
    @DisplayName("Defaults the criterion to quantity when none is given")
    void givenNullSortBy_whenExecuting_thenDefaultsToQuantity() {
        when(orderSalesGateway.findSales(any())).thenReturn(List.of(
            anOrderSales().withItem(line("Margherita", 1, "40.00")).build()));

        final Result<TopProductsResponse> result =
            useCase.execute(new GetTopProductsQuery(FROM, TO, null, null));

        assertThat(result.value().sortBy()).isEqualTo("quantity");
    }

    @Test
    @DisplayName("Rejects a missing period and reads no source")
    void givenMissingPeriod_whenExecuting_thenValidationFailure() {
        final Result<TopProductsResponse> result =
            useCase.execute(new GetTopProductsQuery(null, null, ProductSortBy.QUANTITY, null));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        verifyNoInteractions(orderSalesGateway);
    }
}
