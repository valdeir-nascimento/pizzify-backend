package com.pizzify.customer.application.retrieve.list;

import com.pizzify.customer.application.common.CustomerResponse;
import com.pizzify.customer.domain.aggregate.Customer;
import com.pizzify.customer.domain.gateway.CustomerQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListCustomersUseCaseImpl implements ListCustomersUseCase {

    private final CustomerQueryGateway customerQuery;

    @Override
    @Transactional(readOnly = true)
    public Result<PageResult<CustomerResponse>> execute(ListCustomersQuery query) {
        int page = Math.max(query.page(), 0);
        int size = query.size() <= 0 ? 20 : Math.min(query.size(), 100);

        List<Customer> customers = customerQuery.findActive(page, size);
        long total = customerQuery.countActive();

        List<CustomerResponse> content = customers.stream()
            .map(CustomerResponse::from)
            .toList();

        return Result.success(PageResult.of(content, page, size, total));
    }
}
