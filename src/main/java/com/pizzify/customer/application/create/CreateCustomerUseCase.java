package com.pizzify.customer.application.create;

import com.pizzify.customer.application.common.CustomerResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface CreateCustomerUseCase extends CommandUseCase<CreateCustomerCommand, CustomerResponse> {
}
