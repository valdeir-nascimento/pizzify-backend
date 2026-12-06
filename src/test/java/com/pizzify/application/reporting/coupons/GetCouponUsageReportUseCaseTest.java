package com.pizzify.application.reporting.coupons;

import com.pizzify.reporting.application.common.CouponUsageReportResponse;
import com.pizzify.reporting.application.coupons.GetCouponUsageReportQuery;
import com.pizzify.reporting.application.coupons.GetCouponUsageReportUseCaseImpl;
import com.pizzify.reporting.domain.gateway.CouponUsageGateway;
import com.pizzify.reporting.domain.service.CouponUsageCalculator;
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

import static com.pizzify.reporting.support.ReportingTestData.couponUsage;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetCouponUsageReportUseCase")
class GetCouponUsageReportUseCaseTest {

    private static final Instant FROM = Instant.parse("2026-12-01T00:00:00Z");
    private static final Instant TO = Instant.parse("2026-12-31T23:59:59Z");

    @Mock
    CouponUsageGateway couponUsageGateway;

    GetCouponUsageReportUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetCouponUsageReportUseCaseImpl(couponUsageGateway, new CouponUsageCalculator());
    }

    @Test
    @DisplayName("Returns the usage report for the period")
    void givenValidPeriod_whenExecuting_thenReturnsReport() {
        when(couponUsageGateway.findApplications(any())).thenReturn(List.of(
            couponUsage("PIZZA10", "8.00"),
            couponUsage("PIZZA10", "6.00")));

        final Result<CouponUsageReportResponse> result =
            useCase.execute(new GetCouponUsageReportQuery(FROM, TO));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().ordersWithCoupon()).isEqualTo(2);
        assertThat(result.value().totalDiscount()).isEqualByComparingTo("14.00");
        assertThat(result.value().byCoupon()).hasSize(1);
        assertThat(result.value().byCoupon().getFirst().couponCode()).isEqualTo("PIZZA10");
    }

    @Test
    @DisplayName("Rejects a missing period and reads no source")
    void givenMissingPeriod_whenExecuting_thenValidationFailure() {
        final Result<CouponUsageReportResponse> result =
            useCase.execute(new GetCouponUsageReportQuery(FROM, null));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        verifyNoInteractions(couponUsageGateway);
    }
}
