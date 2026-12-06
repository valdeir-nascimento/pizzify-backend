package com.pizzify.application.reporting.sales;

import com.pizzify.reporting.application.common.SalesReportResponse;
import com.pizzify.reporting.application.sales.GetSalesReportQuery;
import com.pizzify.reporting.application.sales.GetSalesReportUseCaseImpl;
import com.pizzify.reporting.domain.enums.ReportingErrorCodes;
import com.pizzify.reporting.domain.gateway.CouponUsageGateway;
import com.pizzify.reporting.domain.gateway.OrderSalesGateway;
import com.pizzify.reporting.domain.service.SalesReportCalculator;
import com.pizzify.reporting.domain.valueobject.Period;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static com.pizzify.reporting.support.ReportingTestData.anOrderSales;
import static com.pizzify.reporting.support.ReportingTestData.couponUsage;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetSalesReportUseCase")
class GetSalesReportUseCaseTest {

    private static final Instant FROM = Instant.parse("2026-12-01T00:00:00Z");
    private static final Instant TO = Instant.parse("2026-12-31T23:59:59Z");

    @Mock
    OrderSalesGateway orderSalesGateway;

    @Mock
    CouponUsageGateway couponUsageGateway;

    GetSalesReportUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetSalesReportUseCaseImpl(orderSalesGateway, couponUsageGateway, new SalesReportCalculator());
    }

    @Test
    @DisplayName("Reads both sources for the period and returns the net sales report")
    void givenValidPeriod_whenExecuting_thenReturnsNetReport() {
        when(orderSalesGateway.findSales(any())).thenReturn(List.of(anOrderSales().withTotal("80.00").build()));
        when(couponUsageGateway.findApplications(any())).thenReturn(List.of());

        final Result<SalesReportResponse> result = useCase.execute(new GetSalesReportQuery(FROM, TO));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().from()).isEqualTo(FROM);
        assertThat(result.value().to()).isEqualTo(TO);
        assertThat(result.value().grossRevenue()).isEqualByComparingTo("80.00");
        assertThat(result.value().netRevenue()).isEqualByComparingTo("80.00");
        assertThat(result.value().orderCount()).isEqualTo(1);

        final ArgumentCaptor<Period> period = ArgumentCaptor.forClass(Period.class);
        verify(orderSalesGateway).findSales(period.capture());
        assertThat(period.getValue().startsAt()).isEqualTo(FROM);
        assertThat(period.getValue().endsAt()).isEqualTo(TO);
    }

    @Test
    @DisplayName("Deducts matched coupon discounts from the net revenue")
    void givenDiscounts_whenExecuting_thenNetIsReduced() {
        final var order = anOrderSales().withTotal("80.00").build();
        when(orderSalesGateway.findSales(any())).thenReturn(List.of(order));
        when(couponUsageGateway.findApplications(any()))
            .thenReturn(List.of(couponUsage(order.orderId(), "PIZZA10", "8.00")));

        final Result<SalesReportResponse> result = useCase.execute(new GetSalesReportQuery(FROM, TO));

        assertThat(result.value().totalDiscount()).isEqualByComparingTo("8.00");
        assertThat(result.value().netRevenue()).isEqualByComparingTo("72.00");
    }

    @Test
    @DisplayName("Rejects a missing period with a validation error and reads no source")
    void givenMissingPeriod_whenExecuting_thenValidationFailure() {
        final Result<SalesReportResponse> result = useCase.execute(new GetSalesReportQuery(null, TO));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().code()).isEqualTo(ReportingErrorCodes.VALIDATION_FAILED.code());
        verifyNoInteractions(orderSalesGateway, couponUsageGateway);
    }

    @Test
    @DisplayName("Rejects an inverted period (to before from)")
    void givenInvertedPeriod_whenExecuting_thenValidationFailure() {
        final Result<SalesReportResponse> result = useCase.execute(new GetSalesReportQuery(TO, FROM));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        verify(orderSalesGateway, never()).findSales(any());
    }
}
