package com.pizzify.inventory.infrastructure.persistence.repository;

import com.pizzify.inventory.domain.enums.StockItemStatus;
import com.pizzify.inventory.infrastructure.persistence.entity.StockItemJpaEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class StockItemSpecifications {

    private StockItemSpecifications() {
    }

    public static Specification<StockItemJpaEntity> byFilter(final StockItemStatus status, final String name) {
        return (root, query, cb) -> {
            final List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (name != null && !name.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
