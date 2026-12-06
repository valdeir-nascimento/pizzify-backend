package com.pizzify.reporting.application.sales;

import com.pizzify.reporting.application.common.SalesReportResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetSalesReportUseCase extends QueryUseCase<GetSalesReportQuery, SalesReportResponse> {
}
