package com.pizzify.product.application.deactivate;

import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface DeactivateProductUseCase extends CommandUseCase<DeactivateProductCommand, ProductResponse> {
}
