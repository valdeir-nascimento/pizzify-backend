package com.pizzify.inventory.infrastructure.persistence.adapter;

import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.enums.StockItemStatus;
import com.pizzify.inventory.domain.gateway.StockItemPersistenceGateway;
import com.pizzify.inventory.domain.gateway.StockItemQueryGateway;
import com.pizzify.inventory.infrastructure.persistence.entity.StockItemJpaEntity;
import com.pizzify.inventory.infrastructure.persistence.mapper.StockItemPersistenceMapper;
import com.pizzify.inventory.infrastructure.persistence.repository.StockItemJpaRepository;
import com.pizzify.inventory.infrastructure.persistence.repository.StockItemSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class StockItemRepositoryAdapter implements StockItemPersistenceGateway, StockItemQueryGateway {

    private final StockItemJpaRepository stockItemJpaRepository;
    private final StockItemPersistenceMapper mapper;

    @Override
    public StockItem save(final StockItem stockItem) {
        final StockItemJpaEntity entity = stockItemJpaRepository.findById(stockItem.getId().getValue())
            .orElseGet(StockItemJpaEntity::new);
        mapper.apply(stockItem, entity);
        stockItemJpaRepository.save(entity);
        return stockItem;
    }

    @Override
    public Optional<StockItem> findById(final StockItemId id) {
        return stockItemJpaRepository.findById(id.getValue()).map(mapper::from);
    }

    @Override
    public boolean existsByName(final String name) {
        return stockItemJpaRepository.existsByNameIgnoreCase(name);
    }

    @Override
    public List<StockItem> findAll(final StockItemStatus status, final String name, final int page, final int size) {
        final PageRequest pageable = PageRequest.of(page, size, Sort.by("name"));
        final Specification<StockItemJpaEntity> spec = StockItemSpecifications.byFilter(status, name);
        return stockItemJpaRepository.findAll(spec, pageable).map(mapper::from).getContent();
    }

    @Override
    public long count(final StockItemStatus status, final String name) {
        return stockItemJpaRepository.count(StockItemSpecifications.byFilter(status, name));
    }

    @Override
    public List<StockItem> findBelowMinimum() {
        return stockItemJpaRepository.findBelowMinimum().stream().map(mapper::from).toList();
    }
}
