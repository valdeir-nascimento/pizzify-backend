package com.pizzify.kitchen.application.retrieve.get;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetKitchenTicketByOrderUseCase extends QueryUseCase<GetKitchenTicketByOrderQuery, KitchenTicketResponse> {
}
