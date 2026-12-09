package com.pizzify.delivery.infrastructure.persistence.mapper;

import com.pizzify.delivery.domain.aggregate.Delivery;
import com.pizzify.delivery.domain.aggregate.DeliveryId;
import com.pizzify.delivery.domain.valueobject.CustomerContactSnapshot;
import com.pizzify.delivery.domain.valueobject.DeliveryAddressSnapshot;
import com.pizzify.delivery.infrastructure.persistence.entity.DeliveryJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class DeliveryPersistenceMapper {

    public Delivery from(final DeliveryJpaEntity entity) {
        final DeliveryAddressSnapshot address = DeliveryAddressSnapshot.reconstitute(
            entity.getStreet(),
            entity.getNumber(),
            entity.getComplement(),
            entity.getDistrict(),
            entity.getCity(),
            entity.getState(),
            entity.getZipCode());
        final CustomerContactSnapshot contact = CustomerContactSnapshot.reconstitute(
            entity.getCustomerName(),
            entity.getCustomerPhone());

        return Delivery.builder()
            .id(DeliveryId.of(entity.getId()))
            .orderId(entity.getOrderId())
            .address(address)
            .contact(contact)
            .courierId(entity.getCourierId())
            .status(entity.getStatus())
            .failureReason(entity.getFailureReason())
            .openedAt(entity.getOpenedAt())
            .dispatchedAt(entity.getDispatchedAt())
            .deliveredAt(entity.getDeliveredAt())
            .failedAt(entity.getFailedAt())
            .build();
    }

    public DeliveryJpaEntity from(final Delivery delivery) {
        final DeliveryJpaEntity entity = new DeliveryJpaEntity();
        apply(delivery, entity);
        return entity;
    }

    public void apply(final Delivery delivery, final DeliveryJpaEntity entity) {
        entity.setId(delivery.getId().getValue());
        entity.setOrderId(delivery.getOrderId());
        entity.setCourierId(delivery.getCourierId());
        entity.setStatus(delivery.getStatus());
        entity.setFailureReason(delivery.getFailureReason());

        final DeliveryAddressSnapshot address = delivery.getAddress();
        entity.setStreet(address.street());
        entity.setNumber(address.number());
        entity.setComplement(address.complement());
        entity.setDistrict(address.district());
        entity.setCity(address.city());
        entity.setState(address.state());
        entity.setZipCode(address.zipCode());

        final CustomerContactSnapshot contact = delivery.getContact();
        entity.setCustomerName(contact.name());
        entity.setCustomerPhone(contact.phone());

        entity.setOpenedAt(delivery.getOpenedAt());
        entity.setDispatchedAt(delivery.getDispatchedAt());
        entity.setDeliveredAt(delivery.getDeliveredAt());
        entity.setFailedAt(delivery.getFailedAt());
    }
}
