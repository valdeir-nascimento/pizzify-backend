package com.pizzify.reporting.application.facade;

import com.pizzify.reporting.application.common.CouponUsageReportResponse;
import com.pizzify.reporting.application.common.KitchenProductionReportResponse;
import com.pizzify.reporting.application.common.SalesReportResponse;
import com.pizzify.reporting.application.common.TopProductsResponse;
import com.pizzify.reporting.application.coupons.GetCouponUsageReportQuery;
import com.pizzify.reporting.application.coupons.GetCouponUsageReportUseCase;
import com.pizzify.reporting.application.production.GetKitchenProductionReportQuery;
import com.pizzify.reporting.application.production.GetKitchenProductionReportUseCase;
import com.pizzify.reporting.application.products.GetTopProductsQuery;
import com.pizzify.reporting.application.products.GetTopProductsUseCase;
import com.pizzify.reporting.application.sales.GetSalesReportQuery;
import com.pizzify.reporting.application.sales.GetSalesReportUseCase;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReportingFacadeApplicationService implements ReportingFacade {

    private final GetSalesReportUseCase getSalesReportUseCase;
    private final GetTopProductsUseCase getTopProductsUseCase;
    private final GetCouponUsageReportUseCase getCouponUsageReportUseCase;
    private final GetKitchenProductionReportUseCase getKitchenProductionReportUseCase;

    @Override
    public Result<SalesReportResponse> sales(final GetSalesReportQuery query) {
        return getSalesReportUseCase.execute(query);
    }

    @Override
    public Result<TopProductsResponse> topProducts(final GetTopProductsQuery query) {
        return getTopProductsUseCase.execute(query);
    }

    @Override
    public Result<CouponUsageReportResponse> couponUsage(final GetCouponUsageReportQuery query) {
        return getCouponUsageReportUseCase.execute(query);
    }

    @Override
    public Result<KitchenProductionReportResponse> kitchenProduction(final GetKitchenProductionReportQuery query) {
        return getKitchenProductionReportUseCase.execute(query);
    }
}
