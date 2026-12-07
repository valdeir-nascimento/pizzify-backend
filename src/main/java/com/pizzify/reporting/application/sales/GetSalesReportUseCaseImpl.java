package com.pizzify.reporting.application.sales;

import com.pizzify.reporting.application.common.PeriodValidation;
import com.pizzify.reporting.application.common.SalesReportResponse;
import com.pizzify.reporting.domain.gateway.CouponUsageGateway;
import com.pizzify.reporting.domain.gateway.OrderSalesGateway;
import com.pizzify.reporting.domain.report.SalesReport;
import com.pizzify.reporting.domain.service.SalesReportCalculator;
import com.pizzify.reporting.domain.valueobject.Period;
import com.pizzify.shared.application.ApplicationError;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetSalesReportUseCaseImpl implements GetSalesReportUseCase {

    private final OrderSalesGateway orderSalesGateway;
    private final CouponUsageGateway couponUsageGateway;
    private final SalesReportCalculator calculator;

    @Override
    @Transactional(readOnly = true)
    public Result<SalesReportResponse> execute(final GetSalesReportQuery query) {
        final Optional<ApplicationError> error = PeriodValidation.check(query.from(), query.to());
        if (error.isPresent()) {
            return Result.failure(error.get());
        }
        final Period period = Period.of(query.from(), query.to());
        final SalesReport report = calculator.calculate(
            orderSalesGateway.findSales(period),
            couponUsageGateway.findApplications(period)
        );
        return Result.success(SalesReportResponse.from(period, report));
    }
}
