package com.pizzify.delivery.infrastructure.persistence.adapter;

import com.pizzify.delivery.domain.aggregate.Delivery;
import com.pizzify.delivery.domain.aggregate.DeliveryId;
import com.pizzify.delivery.domain.enums.DeliveryStatus;
import com.pizzify.delivery.domain.gateway.DeliveryPersistenceGateway;
import com.pizzify.delivery.domain.gateway.DeliveryQueryGateway;
import com.pizzify.delivery.infrastructure.persistence.entity.DeliveryJpaEntity;
import com.pizzify.delivery.infrastructure.persistence.mapper.DeliveryPersistenceMapper;
import com.pizzify.delivery.infrastructure.persistence.repository.DeliveryJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class DeliveryRepositoryAdapter implements DeliveryPersistenceGateway, DeliveryQueryGateway {

    private final DeliveryJpaRepository deliveryJpaRepository;
    private final DeliveryPersistenceMapper mapper;

    @Override
    public Delivery save(final Delivery delivery) {
        final DeliveryJpaEntity entity = deliveryJpaRepository.findById(delivery.getId().getValue())
            .map(managed -> {
                mapper.apply(delivery, managed);
                return managed;
            })
            .orElseGet(() -> mapper.from(delivery));
        deliveryJpaRepository.save(entity);
        return delivery;
    }

    @Override
    public Optional<Delivery> findById(final DeliveryId id) {
        return deliveryJpaRepository.findById(id.getValue()).map(mapper::from);
    }

    @Override
    public Optional<Delivery> findByOrderId(final UUID orderId) {
        return deliveryJpaRepository.findByOrderId(orderId).map(mapper::from);
    }

    @Override
    public boolean existsByOrderId(final UUID orderId) {
        return deliveryJpaRepository.existsByOrderId(orderId);
    }

    @Override
    public List<Delivery> findAll(final DeliveryStatus status, final UUID courierId, final int page, final int size) {
        final PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "openedAt"));
        final Page<DeliveryJpaEntity> result = deliveryJpaRepository.search(status, courierId, pageable);
        return result.map(mapper::from).getContent();
    }

    @Override
    public long count(final DeliveryStatus status, final UUID courierId) {
        return deliveryJpaRepository.countSearch(status, courierId);
    }
}
