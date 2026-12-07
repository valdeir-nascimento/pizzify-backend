package com.pizzify.reporting.application.production;

import com.pizzify.reporting.application.common.KitchenProductionReportResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetKitchenProductionReportUseCase
    extends QueryUseCase<GetKitchenProductionReportQuery, KitchenProductionReportResponse> {
}
