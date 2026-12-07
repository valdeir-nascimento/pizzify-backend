package com.pizzify.order.infrastructure.acl;

import com.pizzify.customer.application.common.CustomerResponse;
import com.pizzify.customer.application.facade.CustomerFacade;
import com.pizzify.customer.application.retrieve.get.GetCustomerByIdQuery;
import com.pizzify.order.domain.gateway.CustomerLookupGateway;
import com.pizzify.order.domain.gateway.view.AddressView;
import com.pizzify.order.domain.gateway.view.CustomerView;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CustomerLookupAdapter implements CustomerLookupGateway {

    private static final String ACTIVE = "ACTIVE";

    private final CustomerFacade customerFacade;

    @Override
    public Optional<CustomerView> find(final UUID customerId) {
        final Result<CustomerResponse> result = customerFacade.getById(new GetCustomerByIdQuery(customerId));
        if (result.isFailure()) {
            return Optional.empty();
        }
        final CustomerResponse customer = result.value();
        final List<AddressView> addresses = customer.addresses().stream()
            .map(address -> new AddressView(
                address.id(),
                address.street(),
                address.number(),
                address.complement(),
                address.district(),
                address.city(),
                address.state(),
                address.zipCode()))
            .toList();
        return Optional.of(new CustomerView(ACTIVE.equals(customer.status()), customer.name(), customer.phone(), addresses));
    }
}
