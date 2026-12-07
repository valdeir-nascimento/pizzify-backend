package com.pizzify.customer.application.retrieve.get;

import com.pizzify.customer.application.common.CustomerRefusals;
import com.pizzify.customer.application.common.CustomerResponse;
import com.pizzify.customer.domain.aggregate.CustomerId;
import com.pizzify.customer.domain.gateway.CustomerPersistenceGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetCustomerByIdUseCaseImpl implements GetCustomerByIdUseCase {

    private final CustomerPersistenceGateway customerPersistence;

    @Override
    @Transactional(readOnly = true)
    public Result<CustomerResponse> execute(GetCustomerByIdQuery query) {
        return customerPersistence.findById(CustomerId.of(query.id()))
            .map(customer -> Result.success(CustomerResponse.from(customer)))
            .orElseGet(() -> Result.failure(CustomerRefusals.notFound()));
    }
}
