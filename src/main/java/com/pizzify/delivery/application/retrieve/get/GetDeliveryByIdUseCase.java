package com.pizzify.delivery.application.retrieve.get;

import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetDeliveryByIdUseCase extends QueryUseCase<GetDeliveryByIdQuery, DeliveryResponse> {
}
