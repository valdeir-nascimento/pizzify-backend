package com.pizzify.kitchen.infrastructure.persistence.repository;

import com.pizzify.kitchen.domain.enums.ProductionStatus;
import com.pizzify.kitchen.domain.gateway.view.KitchenProductionRow;
import com.pizzify.kitchen.infrastructure.persistence.entity.KitchenTicketJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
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

    /**
     * Comandas abertas no intervalo [from, to] (inclusivo), projetadas apenas nos campos escalares
     * (status e marcos de tempo) — não toca na coleção lazy {@code items} — para o relatório de
     * produção (008), ordenadas por {@code openedAt}.
     */
    @Query("""
        SELECT new com.pizzify.kitchen.domain.gateway.view.KitchenProductionRow(
            t.status, t.openedAt, t.readyAt)
        FROM KitchenTicketJpaEntity t
        WHERE t.openedAt >= :from AND t.openedAt <= :to
        ORDER BY t.openedAt ASC
        """)
    List<KitchenProductionRow> findOpenedBetween(@Param("from") Instant from, @Param("to") Instant to);
}
