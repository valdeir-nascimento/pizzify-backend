package com.pizzify.notification.infrastructure.acl;

import com.pizzify.customer.application.common.CustomerResponse;
import com.pizzify.customer.application.facade.CustomerLookupFacade;
import com.pizzify.customer.application.retrieve.get.GetCustomerByIdQuery;
import com.pizzify.notification.domain.gateway.CustomerLookupGateway;
import com.pizzify.notification.domain.gateway.view.CustomerContact;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * ACL de entrada do {@code notification}: lê o cliente pela porta pública estreita do {@code customer}
 * ({@link CustomerLookupFacade}) e traduz o {@link CustomerResponse} para a view própria
 * {@link CustomerContact} (nome/e-mail/telefone). O domínio do {@code notification} não conhece tipos do
 * {@code customer} (NOT-INTEG-002). Nome explícito do bean para não colidir com homônimos de outros contextos.
 */
@Component("notificationCustomerLookupAdapter")
@RequiredArgsConstructor
public class CustomerLookupAdapter implements CustomerLookupGateway {

    private final CustomerLookupFacade customerLookup;

    @Override
    public Optional<CustomerContact> find(final UUID customerId) {
        final Result<CustomerResponse> result = customerLookup.getById(new GetCustomerByIdQuery(customerId));
        if (result.isFailure()) {
            return Optional.empty();
        }
        final CustomerResponse customer = result.value();
        return Optional.of(new CustomerContact(customer.name(), customer.email(), customer.phone()));
    }
}
