package com.pizzify.delivery.infrastructure.persistence.mapper;

import com.pizzify.delivery.domain.aggregate.Courier;
import com.pizzify.delivery.domain.aggregate.CourierId;
import com.pizzify.delivery.infrastructure.persistence.entity.CourierJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class CourierPersistenceMapper {

    public Courier from(final CourierJpaEntity entity) {
        return Courier.builder()
            .id(CourierId.of(entity.getId()))
            .name(entity.getName())
            .phone(entity.getPhone())
            .active(entity.isActive())
            .build();
    }

    public CourierJpaEntity from(final Courier courier) {
        final CourierJpaEntity entity = new CourierJpaEntity();
        apply(courier, entity);
        return entity;
    }

    public void apply(final Courier courier, final CourierJpaEntity entity) {
        entity.setId(courier.getId().getValue());
        entity.setName(courier.getName());
        entity.setPhone(courier.getPhone());
        entity.setActive(courier.isActive());
    }
}
