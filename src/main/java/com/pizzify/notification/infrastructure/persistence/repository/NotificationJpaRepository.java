package com.pizzify.notification.infrastructure.persistence.repository;

import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationEvent;
import com.pizzify.notification.domain.enums.NotificationStatus;
import com.pizzify.notification.infrastructure.persistence.entity.NotificationJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface NotificationJpaRepository extends JpaRepository<NotificationJpaEntity, UUID> {

    @Query("""
        SELECT CASE WHEN COUNT(n) > 0 THEN TRUE ELSE FALSE END
        FROM NotificationJpaEntity n
        WHERE n.orderId = :orderId
          AND n.event = :event
          AND n.channel = :channel
        """)
    boolean existsForOrderEventChannel(
        @Param("orderId") UUID orderId,
        @Param("event") NotificationEvent event,
        @Param("channel") NotificationChannel channel);

    List<NotificationJpaEntity> findByOrderIdOrderByCreatedAtDesc(UUID orderId);

    @Query("""
        SELECT n
        FROM NotificationJpaEntity n
        WHERE (:status IS NULL OR n.status = :status)
          AND (:channel IS NULL OR n.channel = :channel)
          AND (:event IS NULL OR n.event = :event)
          AND (:from IS NULL OR n.createdAt >= :from)
          AND (:to IS NULL OR n.createdAt <= :to)
        """)
    Page<NotificationJpaEntity> search(
        @Param("status") NotificationStatus status,
        @Param("channel") NotificationChannel channel,
        @Param("event") NotificationEvent event,
        @Param("from") Instant from,
        @Param("to") Instant to,
        Pageable pageable);

    @Query("""
        SELECT COUNT(n)
        FROM NotificationJpaEntity n
        WHERE (:status IS NULL OR n.status = :status)
          AND (:channel IS NULL OR n.channel = :channel)
          AND (:event IS NULL OR n.event = :event)
          AND (:from IS NULL OR n.createdAt >= :from)
          AND (:to IS NULL OR n.createdAt <= :to)
        """)
    long countSearch(
        @Param("status") NotificationStatus status,
        @Param("channel") NotificationChannel channel,
        @Param("event") NotificationEvent event,
        @Param("from") Instant from,
        @Param("to") Instant to);
}
