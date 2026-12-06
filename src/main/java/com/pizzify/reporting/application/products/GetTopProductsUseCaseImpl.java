package com.pizzify.reporting.application.products;

import com.pizzify.reporting.application.common.PeriodValidation;
import com.pizzify.reporting.application.common.TopProductsResponse;
import com.pizzify.reporting.domain.enums.ProductSortBy;
import com.pizzify.reporting.domain.gateway.OrderSalesGateway;
import com.pizzify.reporting.domain.report.ProductRanking;
import com.pizzify.reporting.domain.service.ProductRankingCalculator;
import com.pizzify.reporting.domain.valueobject.Period;
import com.pizzify.shared.application.ApplicationError;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetTopProductsUseCaseImpl implements GetTopProductsUseCase {

    private final OrderSalesGateway orderSalesGateway;
    private final ProductRankingCalculator calculator;

    @Override
    @Transactional(readOnly = true)
    public Result<TopProductsResponse> execute(final GetTopProductsQuery query) {
        final Optional<ApplicationError> error = PeriodValidation.check(query.from(), query.to());
        if (error.isPresent()) {
            return Result.failure(error.get());
        }

        final Period period = Period.of(query.from(), query.to());
        final ProductSortBy sortBy = query.sortBy() == null ? ProductSortBy.QUANTITY : query.sortBy();

        final ProductRanking ranking = calculator.calculate(
            orderSalesGateway.findSales(period),
            sortBy,
            query.limit()
        );
        return Result.success(TopProductsResponse.from(period, sortBy, query.limit(), ranking));
    }
}
