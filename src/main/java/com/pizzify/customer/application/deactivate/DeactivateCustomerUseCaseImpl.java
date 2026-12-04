package com.pizzify.customer.application.deactivate;

import com.pizzify.customer.application.common.CustomerRefusals;
import com.pizzify.customer.domain.aggregate.Customer;
import com.pizzify.customer.domain.aggregate.CustomerId;
import com.pizzify.customer.domain.gateway.CustomerPersistenceGateway;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DeactivateCustomerUseCaseImpl implements DeactivateCustomerUseCase {

    private final CustomerPersistenceGateway customerPersistence;

    @Override
    @Transactional
    public Result<Void> execute(DeactivateCustomerCommand command) {
        final Optional<Customer> found = customerPersistence.findById(CustomerId.of(command.id()));

        if (found.isEmpty()) {
            return Result.failure(CustomerRefusals.notFound());
        }

        final Customer customer = found.get();
        final Notification notification = Notification.create();

        // O Notification absorve as recusas do domínio (DomainException) — nada de try/catch aqui.
        notification.validate(() -> {
            customer.deactivate();
            return customer;
        });

        if (notification.hasErrors()) {
            return Result.failure(CustomerRefusals.from(notification));
        }

        customerPersistence.save(customer);
        return Result.success(null);
    }
}
