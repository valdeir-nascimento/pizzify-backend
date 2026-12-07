package com.pizzify.delivery.application.courier.list;

import com.pizzify.delivery.application.common.CourierResponse;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.QueryUseCase;

public interface ListCouriersUseCase extends QueryUseCase<ListCouriersQuery, PageResult<CourierResponse>> {
}
