package com.pizzify.inventory.infrastructure.persistence.repository;

import com.pizzify.inventory.domain.enums.MovementType;
import com.pizzify.inventory.infrastructure.persistence.entity.StockMovementJpaEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Filtro de movimentações por insumo com recortes opcionais (tipo/período). Construído por
 * Criteria em vez de {@code (:param IS NULL OR ...)} em JPQL: assim parâmetros nulos nunca são
 * vinculados, evitando no Postgres o erro {@code 42P18 "could not determine data type of parameter"}.
 */
public final class StockMovementSpecifications {

    private StockMovementSpecifications() {
    }

    public static Specification<StockMovementJpaEntity> byItem(
        final UUID itemId, final MovementType type, final Instant from, final Instant to) {
        return (root, query, cb) -> {
            final List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("stockItemId"), itemId));
            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("occurredAt"), from));
            }
            if (to != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("occurredAt"), to));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
