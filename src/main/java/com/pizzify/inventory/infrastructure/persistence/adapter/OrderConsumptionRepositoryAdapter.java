package com.pizzify.inventory.infrastructure.persistence.adapter;

import com.pizzify.inventory.domain.aggregate.OrderConsumption;
import com.pizzify.inventory.domain.gateway.OrderConsumptionPersistenceGateway;
import com.pizzify.inventory.infrastructure.persistence.entity.OrderConsumptionJpaEntity;
import com.pizzify.inventory.infrastructure.persistence.mapper.OrderConsumptionPersistenceMapper;
import com.pizzify.inventory.infrastructure.persistence.repository.OrderConsumptionJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class OrderConsumptionRepositoryAdapter implements OrderConsumptionPersistenceGateway {

    private final OrderConsumptionJpaRepository consumptionJpaRepository;
    private final OrderConsumptionPersistenceMapper mapper;

    @Override
    public OrderConsumption save(final OrderConsumption consumption) {
        final OrderConsumptionJpaEntity entity = new OrderConsumptionJpaEntity();
        mapper.apply(consumption, entity);
        consumptionJpaRepository.save(entity);
        return consumption;
    }

    @Override
    public Optional<OrderConsumption> findByOrderId(final UUID orderId) {
        return consumptionJpaRepository.findByOrderId(orderId).map(mapper::from);
    }

    @Override
    public boolean existsByOrderId(final UUID orderId) {
        return consumptionJpaRepository.existsByOrderId(orderId);
    }
}
