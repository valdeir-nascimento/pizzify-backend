package com.pizzify.customer.infrastructure.persistence.adapter;

import com.pizzify.customer.domain.aggregate.Customer;
import com.pizzify.customer.domain.enums.CustomerStatus;
import com.pizzify.customer.domain.gateway.CustomerQueryGateway;
import com.pizzify.customer.infrastructure.persistence.mapper.CustomerPersistenceMapper;
import com.pizzify.customer.infrastructure.persistence.repository.CustomerJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class CustomerQueryAdapter implements CustomerQueryGateway {

    private final CustomerJpaRepository customerJpaRepository;
    private final CustomerPersistenceMapper mapper;

    @Override
    public List<Customer> findActive(int page, int size) {
        return customerJpaRepository.findByStatus(CustomerStatus.ACTIVE, PageRequest.of(page, size, Sort.by("name")))
            .map(mapper::from)
            .getContent();
    }

    @Override
    public long countActive() {
        return customerJpaRepository.countByStatus(CustomerStatus.ACTIVE);
    }
}
