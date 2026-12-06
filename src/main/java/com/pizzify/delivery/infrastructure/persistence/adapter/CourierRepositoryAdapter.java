package com.pizzify.delivery.infrastructure.persistence.adapter;

import com.pizzify.delivery.domain.aggregate.Courier;
import com.pizzify.delivery.domain.aggregate.CourierId;
import com.pizzify.delivery.domain.gateway.CourierPersistenceGateway;
import com.pizzify.delivery.domain.gateway.CourierQueryGateway;
import com.pizzify.delivery.infrastructure.persistence.entity.CourierJpaEntity;
import com.pizzify.delivery.infrastructure.persistence.mapper.CourierPersistenceMapper;
import com.pizzify.delivery.infrastructure.persistence.repository.CourierJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CourierRepositoryAdapter implements CourierPersistenceGateway, CourierQueryGateway {

    private final CourierJpaRepository courierJpaRepository;
    private final CourierPersistenceMapper mapper;

    @Override
    public Courier save(final Courier courier) {
        final CourierJpaEntity entity = courierJpaRepository.findById(courier.getId().getValue())
            .map(managed -> {
                mapper.apply(courier, managed);
                return managed;
            })
            .orElseGet(() -> mapper.from(courier));
        courierJpaRepository.save(entity);
        return courier;
    }

    @Override
    public Optional<Courier> findById(final CourierId id) {
        return courierJpaRepository.findById(id.getValue()).map(mapper::from);
    }

    @Override
    public List<Courier> findAll(final int page, final int size) {
        final PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        final Page<CourierJpaEntity> result = courierJpaRepository.findAll(pageable);
        return result.map(mapper::from).getContent();
    }

    @Override
    public long count() {
        return courierJpaRepository.count();
    }
}
