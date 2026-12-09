package com.pizzify.inventory.infrastructure.persistence.repository;

import com.pizzify.inventory.infrastructure.persistence.entity.StockItemJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface StockItemJpaRepository
    extends JpaRepository<StockItemJpaEntity, UUID>, JpaSpecificationExecutor<StockItemJpaEntity> {

    boolean existsByNameIgnoreCase(String name);

    @Query("""
        SELECT s
        FROM StockItemJpaEntity s
        WHERE s.status = com.pizzify.inventory.domain.enums.StockItemStatus.ACTIVE
          AND s.currentQuantity < s.minimumQuantity
        ORDER BY s.name
        """)
    List<StockItemJpaEntity> findBelowMinimum();
}
