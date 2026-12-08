package com.pizzify.inventory.infrastructure.persistence.adapter;

import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.aggregate.StockMovement;
import com.pizzify.inventory.domain.enums.MovementType;
import com.pizzify.inventory.domain.gateway.StockMovementPersistenceGateway;
import com.pizzify.inventory.domain.gateway.StockMovementQueryGateway;
import com.pizzify.inventory.infrastructure.persistence.entity.StockMovementJpaEntity;
import com.pizzify.inventory.infrastructure.persistence.mapper.StockMovementPersistenceMapper;
import com.pizzify.inventory.infrastructure.persistence.repository.StockMovementJpaRepository;
import com.pizzify.inventory.infrastructure.persistence.repository.StockMovementSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class StockMovementRepositoryAdapter implements StockMovementPersistenceGateway, StockMovementQueryGateway {

    private final StockMovementJpaRepository movementJpaRepository;
    private final StockMovementPersistenceMapper mapper;

    @Override
    public StockMovement save(final StockMovement movement) {
        final StockMovementJpaEntity entity = new StockMovementJpaEntity();
        mapper.apply(movement, entity);
        movementJpaRepository.save(entity);
        return movement;
    }

    @Override
    public List<StockMovement> saveAll(final List<StockMovement> movements) {
        final List<StockMovementJpaEntity> entities = movements.stream().map(movement -> {
            final StockMovementJpaEntity entity = new StockMovementJpaEntity();
            mapper.apply(movement, entity);
            return entity;
        }).toList();
        movementJpaRepository.saveAll(entities);
        return movements;
    }

    @Override
    public List<StockMovement> findByItem(
        final StockItemId itemId, final MovementType type, final Instant from, final Instant to,
        final int page, final int size) {
        final Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "occurredAt"));
        final Specification<StockMovementJpaEntity> spec =
            StockMovementSpecifications.byItem(itemId.getValue(), type, from, to);
        return movementJpaRepository.findAll(spec, pageable)
            .map(mapper::from)
            .getContent();
    }

    @Override
    public long count(final StockItemId itemId, final MovementType type, final Instant from, final Instant to) {
        return movementJpaRepository.count(StockMovementSpecifications.byItem(itemId.getValue(), type, from, to));
    }
}
