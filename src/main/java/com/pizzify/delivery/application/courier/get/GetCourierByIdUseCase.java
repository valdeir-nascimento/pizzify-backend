package com.pizzify.delivery.application.courier.get;

import com.pizzify.delivery.application.common.CourierResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetCourierByIdUseCase extends QueryUseCase<GetCourierByIdQuery, CourierResponse> {
}
