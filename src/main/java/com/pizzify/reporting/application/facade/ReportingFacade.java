package com.pizzify.reporting.application.facade;

import com.pizzify.reporting.application.common.CouponUsageReportResponse;
import com.pizzify.reporting.application.common.KitchenProductionReportResponse;
import com.pizzify.reporting.application.common.SalesReportResponse;
import com.pizzify.reporting.application.common.TopProductsResponse;
import com.pizzify.reporting.application.coupons.GetCouponUsageReportQuery;
import com.pizzify.reporting.application.production.GetKitchenProductionReportQuery;
import com.pizzify.reporting.application.products.GetTopProductsQuery;
import com.pizzify.reporting.application.sales.GetSalesReportQuery;
import com.pizzify.shared.application.Result;

public interface ReportingFacade {
    Result<SalesReportResponse> sales(GetSalesReportQuery query);

    Result<TopProductsResponse> topProducts(GetTopProductsQuery query);

    Result<CouponUsageReportResponse> couponUsage(GetCouponUsageReportQuery query);

    Result<KitchenProductionReportResponse> kitchenProduction(GetKitchenProductionReportQuery query);
}
