package com.pizzify.notification.infrastructure.persistence.repository;

import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationEvent;
import com.pizzify.notification.infrastructure.persistence.entity.NotificationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface NotificationJpaRepository
    extends JpaRepository<NotificationJpaEntity, UUID>, JpaSpecificationExecutor<NotificationJpaEntity> {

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
}
