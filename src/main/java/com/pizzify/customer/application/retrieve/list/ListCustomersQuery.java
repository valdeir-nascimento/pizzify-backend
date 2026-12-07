package com.pizzify.customer.application.retrieve.list;

import com.pizzify.customer.application.common.CustomerResponse;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Query;

public record ListCustomersQuery(int page, int size) implements Query<PageResult<CustomerResponse>> {
}
