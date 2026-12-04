package com.pizzify.customer.infrastructure.persistence;

import com.pizzify.customer.domain.aggregate.AddressId;
import com.pizzify.customer.domain.aggregate.Customer;
import com.pizzify.customer.domain.aggregate.CustomerId;
import com.pizzify.customer.domain.aggregate.DeliveryAddress;
import com.pizzify.customer.domain.valueobject.Email;
import com.pizzify.customer.domain.valueobject.Phone;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Component
public class CustomerPersistenceMapper {

    public Customer toDomain(CustomerJpaEntity entity) {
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

    public void applyToEntity(Customer customer, CustomerJpaEntity entity) {
        entity.setId(customer.getId().getValue());
        entity.setName(customer.getName());
        entity.setEmail(customer.getEmail().value());
        entity.setPhone(customer.getPhone().value());
        entity.setStatus(customer.getStatus());
        entity.setCreatedAt(customer.getCreatedAt());
        entity.setUpdatedAt(customer.getUpdatedAt());

        reconcileAddresses(customer, entity);
    }

    /**
     * Reconcilia a coleção de endereços por {@link AddressId} em vez de apagar e reinserir tudo
     * (correção do REL-001): atualiza as linhas que permanecem (preservando a identidade), insere as
     * novas e remove as ausentes (via {@code orphanRemoval}). Sincroniza o indicador de padrão.
     */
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
        target.setDefault(address.isDefault());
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
            entity.isDefault());
    }
}
