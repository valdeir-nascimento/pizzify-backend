package com.pizzify.reporting.application.production;

import com.pizzify.reporting.application.common.KitchenProductionReportResponse;
import com.pizzify.reporting.application.common.PeriodValidation;
import com.pizzify.reporting.domain.gateway.KitchenProductionGateway;
import com.pizzify.reporting.domain.report.KitchenProductionReport;
import com.pizzify.reporting.domain.service.KitchenProductionCalculator;
import com.pizzify.reporting.domain.valueobject.Period;
import com.pizzify.shared.application.ApplicationError;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetKitchenProductionReportUseCaseImpl implements GetKitchenProductionReportUseCase {

    private final KitchenProductionGateway kitchenProductionGateway;
    private final KitchenProductionCalculator calculator;

    @Override
    @Transactional(readOnly = true)
    public Result<KitchenProductionReportResponse> execute(final GetKitchenProductionReportQuery query) {
        final Optional<ApplicationError> error = PeriodValidation.check(query.from(), query.to());
        if (error.isPresent()) {
            return Result.failure(error.get());
        }
        final Period period = Period.of(query.from(), query.to());
        final KitchenProductionReport report = calculator.calculate(kitchenProductionGateway.findProduction(period));
        return Result.success(KitchenProductionReportResponse.from(period, report));
    }
}
