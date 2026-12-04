package com.pizzify.customer.application.address.setdefault;

import com.pizzify.customer.application.common.AddressResponse;
import com.pizzify.customer.application.common.CustomerRefusals;
import com.pizzify.customer.domain.aggregate.AddressId;
import com.pizzify.customer.domain.aggregate.Customer;
import com.pizzify.customer.domain.aggregate.CustomerId;
import com.pizzify.customer.domain.aggregate.DeliveryAddress;
import com.pizzify.customer.domain.gateway.CustomerPersistenceGateway;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SetDefaultAddressUseCaseImpl implements SetDefaultAddressUseCase {

    private final CustomerPersistenceGateway customerPersistence;

    @Override
    @Transactional
    public Result<AddressResponse> execute(SetDefaultAddressCommand command) {
        final Optional<Customer> found = customerPersistence.findById(CustomerId.of(command.customerId()));
        if (found.isEmpty()) {
            return Result.failure(CustomerRefusals.notFound());
        }

        final Customer customer = found.get();
        final Notification notification = Notification.create();

        final DeliveryAddress target = notification.validate(
            () -> customer.setDefaultAddress(AddressId.of(command.addressId())));

        if (notification.hasErrors()) {
            return Result.failure(CustomerRefusals.from(notification));
        }

        customerPersistence.save(customer);
        return Result.success(AddressResponse.from(target));
    }
}
