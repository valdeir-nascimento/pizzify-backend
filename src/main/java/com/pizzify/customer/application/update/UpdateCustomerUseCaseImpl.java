package com.pizzify.customer.application.update;

import com.pizzify.customer.application.common.CustomerRefusals;
import com.pizzify.customer.application.common.CustomerResponse;
import com.pizzify.customer.domain.aggregate.Customer;
import com.pizzify.customer.domain.aggregate.CustomerId;
import com.pizzify.customer.domain.gateway.CustomerPersistenceGateway;
import com.pizzify.customer.domain.service.CustomerUniquenessService;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UpdateCustomerUseCaseImpl implements UpdateCustomerUseCase {

    private final CustomerPersistenceGateway customerPersistence;
    private final CustomerUniquenessService customerUniqueness;

    @Override
    @Transactional
    public Result<CustomerResponse> execute(UpdateCustomerCommand command) {
        final Optional<Customer> found = customerPersistence.findById(CustomerId.of(command.id()));

        if (found.isEmpty()) {
            return Result.failure(CustomerRefusals.notFound());
        }

        final Customer customer = found.get();
        final Notification notification = Notification.create();

        // O Notification absorve as recusas do domínio (DomainException) — nada de try/catch aqui.
        notification.validate(() -> {
            customer.update(
                command.name(),
                command.email(),
                command.phone()
            );
            customerUniqueness.ensureAvailableForOther(customer.getEmail(), customer.getId());
            return customer;
        });

        if (notification.hasErrors()) {
            return Result.failure(CustomerRefusals.from(notification));
        }

        customerPersistence.save(customer);
        return Result.success(CustomerResponse.from(customer));
    }
}
