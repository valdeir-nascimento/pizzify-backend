package com.pizzify.customer.application.retrieve.get;

import com.pizzify.customer.application.common.CustomerResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetCustomerByIdUseCase extends QueryUseCase<GetCustomerByIdQuery, CustomerResponse> {
}
