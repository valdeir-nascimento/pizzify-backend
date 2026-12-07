package com.pizzify.customer.application.address.retrieve.list;

import com.pizzify.customer.application.common.AddressResponse;
import com.pizzify.customer.application.common.CustomerRefusals;
import com.pizzify.customer.domain.aggregate.Customer;
import com.pizzify.customer.domain.aggregate.CustomerId;
import com.pizzify.customer.domain.gateway.CustomerPersistenceGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ListAddressesUseCaseImpl implements ListAddressesUseCase {

    private final CustomerPersistenceGateway customerPersistence;

    @Override
    @Transactional(readOnly = true)
    public Result<List<AddressResponse>> execute(ListAddressesQuery query) {
        final Optional<Customer> found = customerPersistence.findById(CustomerId.of(query.customerId()));
        if (found.isEmpty()) {
            return Result.failure(CustomerRefusals.notFound());
        }

        final List<AddressResponse> addresses = found.get().getAddresses().stream()
            .map(AddressResponse::from)
            .toList();
        return Result.success(addresses);
    }
}
