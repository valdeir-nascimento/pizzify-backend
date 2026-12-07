package com.pizzify.delivery.application.fail;

import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface FailDeliveryUseCase extends CommandUseCase<FailDeliveryCommand, DeliveryResponse> {
}
