package com.pizzify.inventory.infrastructure.persistence.repository;

import com.pizzify.inventory.domain.enums.MovementType;
import com.pizzify.inventory.infrastructure.persistence.entity.StockMovementJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface StockMovementJpaRepository extends JpaRepository<StockMovementJpaEntity, UUID> {

    @Query("""
        SELECT m
        FROM StockMovementJpaEntity m
        WHERE m.stockItemId = :itemId
          AND (:type IS NULL OR m.type = :type)
          AND (:from IS NULL OR m.occurredAt >= :from)
          AND (:to IS NULL OR m.occurredAt <= :to)
        ORDER BY m.occurredAt DESC
        """)
    Page<StockMovementJpaEntity> findByItem(
        @Param("itemId") UUID itemId,
        @Param("type") MovementType type,
        @Param("from") Instant from,
        @Param("to") Instant to,
        Pageable pageable);

    @Query("""
        SELECT COUNT(m)
        FROM StockMovementJpaEntity m
        WHERE m.stockItemId = :itemId
          AND (:type IS NULL OR m.type = :type)
          AND (:from IS NULL OR m.occurredAt >= :from)
          AND (:to IS NULL OR m.occurredAt <= :to)
        """)
    long countByItem(
        @Param("itemId") UUID itemId,
        @Param("type") MovementType type,
        @Param("from") Instant from,
        @Param("to") Instant to);
}
