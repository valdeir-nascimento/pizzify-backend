package com.pizzify.notification.infrastructure.persistence.repository;

import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationEvent;
import com.pizzify.notification.domain.enums.NotificationStatus;
import com.pizzify.notification.infrastructure.persistence.entity.NotificationJpaEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Filtro de avisos com recortes opcionais (status/canal/evento/período). Construído por Criteria em vez
 * de {@code (:param IS NULL OR ...)} em JPQL: assim parâmetros nulos nunca são vinculados, evitando no
 * Postgres o erro {@code 42P18 "could not determine data type of parameter"}.
 */
public final class NotificationSpecifications {

    private NotificationSpecifications() {
    }

    public static Specification<NotificationJpaEntity> search(
        final NotificationStatus status,
        final NotificationChannel channel,
        final NotificationEvent event,
        final Instant from,
        final Instant to) {
        return (root, query, cb) -> {
            final List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (channel != null) {
                predicates.add(cb.equal(root.get("channel"), channel));
            }
            if (event != null) {
                predicates.add(cb.equal(root.get("event"), event));
            }
            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from));
            }
            if (to != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), to));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
