package com.pizzify.customer.application.facade;

import com.pizzify.customer.application.common.CustomerResponse;
import com.pizzify.customer.application.create.CreateCustomerCommand;
import com.pizzify.customer.application.deactivate.DeactivateCustomerCommand;
import com.pizzify.customer.application.retrieve.get.GetCustomerByIdQuery;
import com.pizzify.customer.application.retrieve.list.ListCustomersQuery;
import com.pizzify.customer.application.update.UpdateCustomerCommand;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;

public interface CustomerFacade {

    Result<CustomerResponse> create(CreateCustomerCommand command);

    Result<CustomerResponse> update(UpdateCustomerCommand command);

    Result<Void> deactivate(DeactivateCustomerCommand command);

    Result<CustomerResponse> getById(GetCustomerByIdQuery query);

    Result<PageResult<CustomerResponse>> list(ListCustomersQuery query);
}
