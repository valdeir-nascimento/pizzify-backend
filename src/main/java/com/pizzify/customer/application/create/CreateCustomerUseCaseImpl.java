package com.pizzify.customer.application.create;

import com.pizzify.customer.application.common.AddressInputMapper;
import com.pizzify.customer.application.common.CustomerRefusals;
import com.pizzify.customer.application.common.CustomerResponse;
import com.pizzify.customer.domain.aggregate.Customer;
import com.pizzify.customer.domain.gateway.CustomerPersistenceGateway;
import com.pizzify.customer.domain.service.CustomerUniquenessService;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateCustomerUseCaseImpl implements CreateCustomerUseCase {

    private final CustomerPersistenceGateway customerPersistence;
    private final CustomerUniquenessService customerUniqueness;

    @Override
    @Transactional
    public Result<CustomerResponse> execute(CreateCustomerCommand command) {
        final Notification notification = Notification.create();

        final Customer customer = notification.validate(() -> {
            final Customer created = Customer.create(
                command.name(),
                command.email(),
                command.phone(),
                AddressInputMapper.toData(command.addresses())
            );
            customerUniqueness.ensureAvailable(created.getEmail());
            return created;
        });

        if (notification.hasErrors()) {
            return Result.failure(CustomerRefusals.from(notification));
        }

        customerPersistence.save(customer);
        return Result.success(CustomerResponse.from(customer));
    }
}
