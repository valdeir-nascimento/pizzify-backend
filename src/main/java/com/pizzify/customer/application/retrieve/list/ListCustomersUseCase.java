package com.pizzify.customer.application.retrieve.list;

import com.pizzify.customer.application.common.CustomerResponse;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.QueryUseCase;

public interface ListCustomersUseCase extends QueryUseCase<ListCustomersQuery, PageResult<CustomerResponse>> {
}
