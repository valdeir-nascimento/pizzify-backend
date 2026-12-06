package com.pizzify.customer.application.address.retrieve.get;

import com.pizzify.customer.application.common.AddressResponse;
import com.pizzify.customer.application.common.CustomerRefusals;
import com.pizzify.customer.domain.aggregate.Customer;
import com.pizzify.customer.domain.aggregate.CustomerId;
import com.pizzify.customer.domain.gateway.CustomerPersistenceGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetAddressUseCaseImpl implements GetAddressUseCase {

    private final CustomerPersistenceGateway customerPersistence;

    @Override
    @Transactional(readOnly = true)
    public Result<AddressResponse> execute(GetAddressQuery query) {
        final Optional<Customer> found = customerPersistence.findById(CustomerId.of(query.customerId()));
        if (found.isEmpty()) {
            return Result.failure(CustomerRefusals.notFound());
        }

        return found.get().getAddresses().stream()
            .filter(address -> address.getId().getValue().equals(query.addressId()))
            .findFirst()
            .<Result<AddressResponse>>map(address -> Result.success(AddressResponse.from(address)))
            .orElseGet(() -> Result.failure(CustomerRefusals.addressNotFound()));
    }
}
