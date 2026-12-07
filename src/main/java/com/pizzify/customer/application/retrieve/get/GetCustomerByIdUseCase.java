package com.pizzify.customer.application.retrieve.get;

import com.pizzify.customer.application.common.CustomerResponse;
import com.pizzify.shared.application.QueryUseCase;

/**
 * Caso de uso de consulta de um cliente por id.
 */
public interface GetCustomerByIdUseCase extends QueryUseCase<GetCustomerByIdQuery, CustomerResponse> {
}
