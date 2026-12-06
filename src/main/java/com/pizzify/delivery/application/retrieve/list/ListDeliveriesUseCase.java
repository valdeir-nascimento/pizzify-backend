package com.pizzify.delivery.application.retrieve.list;

import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.QueryUseCase;

public interface ListDeliveriesUseCase extends QueryUseCase<ListDeliveriesQuery, PageResult<DeliveryResponse>> {
}
