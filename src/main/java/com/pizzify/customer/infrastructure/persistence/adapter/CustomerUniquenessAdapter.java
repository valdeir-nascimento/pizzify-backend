package com.pizzify.customer.infrastructure.persistence.adapter;

import com.pizzify.customer.domain.aggregate.CustomerId;
import com.pizzify.customer.domain.enums.CustomerStatus;
import com.pizzify.customer.domain.gateway.CustomerUniquenessGateway;
import com.pizzify.customer.domain.valueobject.Email;
import com.pizzify.customer.infrastructure.persistence.repository.CustomerJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class CustomerUniquenessAdapter implements CustomerUniquenessGateway {

    private final CustomerJpaRepository customerJpaRepository;

    @Override
    public boolean existsActiveByEmail(Email email) {
        return customerJpaRepository.existsCustomerWithEmailAndStatus(email.value(), CustomerStatus.ACTIVE);
    }

    @Override
    public boolean existsActiveByEmailExcluding(Email email, CustomerId excludeId) {
        return customerJpaRepository.existsOtherCustomerWithEmailAndStatus(email.value(), CustomerStatus.ACTIVE, excludeId.getValue());
    }
}
