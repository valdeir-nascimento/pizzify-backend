package com.pizzify.customer.application.facade;

import com.pizzify.customer.application.common.CustomerResponse;
import com.pizzify.customer.application.retrieve.get.GetCustomerByIdQuery;
import com.pizzify.shared.application.Result;

public interface CustomerLookupFacade {
    Result<CustomerResponse> getById(GetCustomerByIdQuery query);
}
