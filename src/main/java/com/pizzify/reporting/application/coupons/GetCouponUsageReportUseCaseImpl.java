package com.pizzify.reporting.application.coupons;

import com.pizzify.reporting.application.common.CouponUsageReportResponse;
import com.pizzify.reporting.application.common.PeriodValidation;
import com.pizzify.reporting.domain.gateway.CouponUsageGateway;
import com.pizzify.reporting.domain.report.CouponUsageReport;
import com.pizzify.reporting.domain.service.CouponUsageCalculator;
import com.pizzify.reporting.domain.valueobject.Period;
import com.pizzify.shared.application.ApplicationError;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetCouponUsageReportUseCaseImpl implements GetCouponUsageReportUseCase {

    private final CouponUsageGateway couponUsageGateway;
    private final CouponUsageCalculator calculator;

    @Override
    @Transactional(readOnly = true)
    public Result<CouponUsageReportResponse> execute(final GetCouponUsageReportQuery query) {
        final Optional<ApplicationError> error = PeriodValidation.check(query.from(), query.to());
        if (error.isPresent()) {
            return Result.failure(error.get());
        }
        final Period period = Period.of(query.from(), query.to());
        final CouponUsageReport report = calculator.calculate(couponUsageGateway.findApplications(period));
        return Result.success(CouponUsageReportResponse.from(period, report));
    }
}
