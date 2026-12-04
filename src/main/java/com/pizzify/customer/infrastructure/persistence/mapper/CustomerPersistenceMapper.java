package com.pizzify.customer.infrastructure.persistence.mapper;

import com.pizzify.customer.domain.aggregate.AddressId;
import com.pizzify.customer.domain.aggregate.Customer;
import com.pizzify.customer.domain.aggregate.CustomerId;
import com.pizzify.customer.domain.aggregate.DeliveryAddress;
import com.pizzify.customer.domain.valueobject.Email;
import com.pizzify.customer.domain.valueobject.Phone;
import com.pizzify.customer.infrastructure.persistence.entity.CustomerJpaEntity;
import com.pizzify.customer.infrastructure.persistence.entity.DeliveryAddressJpaEntity;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class CustomerPersistenceMapper {

    public Customer from(CustomerJpaEntity entity) {
        List<DeliveryAddress> addresses = entity.getAddresses().stream()
            .map(this::toDomainAddress)
            .toList();
        return Customer.reconstitute(
            CustomerId.of(entity.getId()),
            entity.getName(),
            Email.ofTrusted(entity.getEmail()),
            Phone.ofTrusted(entity.getPhone()),
            entity.getStatus(),
            addresses,
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }

    public CustomerJpaEntity from(Customer customer) {
        final CustomerJpaEntity entity = new CustomerJpaEntity();
        apply(customer, entity);
        return entity;
    }

    public void apply(Customer customer, CustomerJpaEntity entity) {
        entity.setId(customer.getId().getValue());
        entity.setName(customer.getName());
        entity.setEmail(customer.getEmail().value());
        entity.setPhone(customer.getPhone().value());
        entity.setStatus(customer.getStatus());
        entity.setCreatedAt(customer.getCreatedAt());
        entity.setUpdatedAt(customer.getUpdatedAt());

        reconcileAddresses(customer, entity);
    }

    private void reconcileAddresses(Customer customer, CustomerJpaEntity entity) {
        final Map<UUID, DeliveryAddressJpaEntity> existingById = new HashMap<>();
        for (DeliveryAddressJpaEntity existing : entity.getAddresses()) {
            existingById.put(existing.getId(), existing);
        }

        final Set<UUID> desiredIds = new HashSet<>();
        for (DeliveryAddress address : customer.getAddresses()) {
            final UUID id = address.getId().getValue();
            desiredIds.add(id);

            DeliveryAddressJpaEntity target = existingById.get(id);
            if (target == null) {
                target = new DeliveryAddressJpaEntity();
                target.setId(id);
                target.setCustomer(entity);
                entity.getAddresses().add(target);
            }
            applyAddressFields(address, target);
        }

        entity.getAddresses().removeIf(existing -> !desiredIds.contains(existing.getId()));
    }

    private void applyAddressFields(DeliveryAddress address, DeliveryAddressJpaEntity target) {
        target.setStreet(address.getStreet());
        target.setNumber(address.getNumber());
        target.setComplement(address.getComplement());
        target.setDistrict(address.getDistrict());
        target.setCity(address.getCity());
        target.setState(address.getState());
        target.setZipCode(address.getZipCode());
        target.setIsDefault(address.isDefault());
    }

    private DeliveryAddress toDomainAddress(DeliveryAddressJpaEntity entity) {
        return DeliveryAddress.reconstitute(
            AddressId.of(entity.getId()),
            entity.getStreet(),
            entity.getNumber(),
            entity.getComplement(),
            entity.getDistrict(),
            entity.getCity(),
            entity.getState(),
            entity.getZipCode(),
            entity.getIsDefault()
        );
    }
}
