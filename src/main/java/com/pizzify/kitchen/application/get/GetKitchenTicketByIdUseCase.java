package com.pizzify.kitchen.application.get;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetKitchenTicketByIdUseCase extends QueryUseCase<GetKitchenTicketByIdQuery, KitchenTicketResponse> {
}
