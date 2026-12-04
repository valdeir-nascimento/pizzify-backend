package com.pizzify.customer.infrastructure.persistence;

import com.pizzify.customer.domain.aggregate.Customer;
import com.pizzify.customer.domain.aggregate.CustomerId;
import com.pizzify.customer.domain.enums.CustomerStatus;
import com.pizzify.customer.domain.gateway.CustomerPersistenceGateway;
import com.pizzify.customer.domain.gateway.CustomerQueryGateway;
import com.pizzify.customer.domain.gateway.CustomerUniquenessGateway;
import com.pizzify.customer.domain.valueobject.Email;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CustomerRepositoryAdapter implements CustomerPersistenceGateway, CustomerQueryGateway, CustomerUniquenessGateway {

    private final CustomerJpaRepository customerJpaRepository;
    private final CustomerPersistenceMapper mapper;

    @Override
    public Customer save(Customer customer) {
        CustomerJpaEntity entity;
        if (customer.isNew()) {
            // Cliente novo: insere direto (o @Version nulo faz o Spring Data usar persist),
            // sem o SELECT desnecessário que o merge com id atribuído faria.
            entity = new CustomerJpaEntity();
        } else {
            // Atualização: carrega a entidade gerenciada (com sua versão) para aplicar as
            // mudanças e permitir o controle de órfãos da coleção de endereços.
            entity = customerJpaRepository.findById(customer.getId().getValue())
                .orElseGet(CustomerJpaEntity::new);
        }
        mapper.applyToEntity(customer, entity);
        customerJpaRepository.save(entity);
        return customer;
    }

    @Override
    public Optional<Customer> findById(CustomerId id) {
        return customerJpaRepository.findById(id.getValue()).map(mapper::toDomain);
    }

    @Override
    public boolean existsActiveByEmail(Email email) {
        return customerJpaRepository.existsCustomerWithEmailAndStatus(email.value(), CustomerStatus.ACTIVE);
    }

    @Override
    public boolean existsActiveByEmailExcluding(Email email, CustomerId excludeId) {
        return customerJpaRepository.existsOtherCustomerWithEmailAndStatus(email.value(), CustomerStatus.ACTIVE, excludeId.getValue());
    }

    @Override
    public List<Customer> findActive(int page, int size) {
        return customerJpaRepository.findByStatus(CustomerStatus.ACTIVE, PageRequest.of(page, size, Sort.by("name")))
            .map(mapper::toDomain)
            .getContent();
    }

    @Override
    public long countActive() {
        return customerJpaRepository.countByStatus(CustomerStatus.ACTIVE);
    }
}
