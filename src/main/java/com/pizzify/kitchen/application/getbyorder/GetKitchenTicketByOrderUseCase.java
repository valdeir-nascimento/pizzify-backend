package com.pizzify.kitchen.application.getbyorder;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetKitchenTicketByOrderUseCase extends QueryUseCase<GetKitchenTicketByOrderQuery, KitchenTicketResponse> {
}
