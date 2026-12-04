package com.pizzify.customer.infrastructure.persistence.adapter;

import com.pizzify.customer.domain.aggregate.Customer;
import com.pizzify.customer.domain.aggregate.CustomerId;
import com.pizzify.customer.domain.gateway.CustomerPersistenceGateway;
import com.pizzify.customer.infrastructure.persistence.entity.CustomerJpaEntity;
import com.pizzify.customer.infrastructure.persistence.mapper.CustomerPersistenceMapper;
import com.pizzify.customer.infrastructure.persistence.repository.CustomerJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CustomerPersistenceAdapter implements CustomerPersistenceGateway {

    private final CustomerJpaRepository customerJpaRepository;
    private final CustomerPersistenceMapper mapper;

    @Override
    public Customer save(Customer customer) {
        final CustomerJpaEntity entity = customerJpaRepository.findById(customer.getId().getValue())
            .map(managed -> {
                mapper.apply(customer, managed);
                return managed;
            }).orElseGet(() -> mapper.from(customer));

        customerJpaRepository.save(entity);

        return customer;
    }

    @Override
    public Optional<Customer> findById(CustomerId id) {
        return customerJpaRepository.findById(id.getValue()).map(mapper::from);
    }
}
