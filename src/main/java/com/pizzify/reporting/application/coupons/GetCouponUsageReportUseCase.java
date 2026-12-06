package com.pizzify.reporting.application.coupons;

import com.pizzify.reporting.application.common.CouponUsageReportResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetCouponUsageReportUseCase extends QueryUseCase<GetCouponUsageReportQuery, CouponUsageReportResponse> {
}
