package com.pizzify.kitchen.infrastructure.persistence.repository;

import com.pizzify.kitchen.domain.enums.ProductionStatus;
import com.pizzify.kitchen.infrastructure.persistence.entity.KitchenTicketJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface KitchenTicketJpaRepository extends JpaRepository<KitchenTicketJpaEntity, UUID> {

    @Override
    @EntityGraph(attributePaths = "items")
    Optional<KitchenTicketJpaEntity> findById(UUID id);

    @EntityGraph(attributePaths = "items")
    Optional<KitchenTicketJpaEntity> findByOrderId(UUID orderId);

    boolean existsByOrderId(UUID orderId);

    @Query("""
        SELECT t
        FROM KitchenTicketJpaEntity t
        WHERE (:status IS NULL OR t.status = :status)
        """)
    Page<KitchenTicketJpaEntity> searchQueue(@Param("status") ProductionStatus status, Pageable pageable);

    @Query("""
        SELECT COUNT(t)
        FROM KitchenTicketJpaEntity t
        WHERE (:status IS NULL OR t.status = :status)
        """)
    long countQueue(@Param("status") ProductionStatus status);
}
