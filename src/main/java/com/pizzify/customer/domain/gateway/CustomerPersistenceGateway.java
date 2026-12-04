package com.pizzify.customer.domain.gateway;

import com.pizzify.customer.domain.aggregate.Customer;
import com.pizzify.customer.domain.aggregate.CustomerId;

import java.util.Optional;

public interface CustomerPersistenceGateway {
    Customer save(Customer customer);

    Optional<Customer> findById(CustomerId id);
}
