package com.pizzify.delivery.application.dispatch;

import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface DispatchDeliveryUseCase extends CommandUseCase<DispatchDeliveryCommand, DeliveryResponse> {
}
