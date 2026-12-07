package com.pizzify.delivery.application.retrieve.getbyorder;

import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetDeliveryByOrderUseCase extends QueryUseCase<GetDeliveryByOrderQuery, DeliveryResponse> {
}
