package com.pizzify.notification.infrastructure.persistence.adapter;

import com.pizzify.notification.domain.aggregate.Notification;
import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationEvent;
import com.pizzify.notification.domain.enums.NotificationStatus;
import com.pizzify.notification.domain.gateway.NotificationQueryGateway;
import com.pizzify.notification.infrastructure.persistence.entity.NotificationJpaEntity;
import com.pizzify.notification.infrastructure.persistence.mapper.NotificationPersistenceMapper;
import com.pizzify.notification.infrastructure.persistence.repository.NotificationJpaRepository;
import com.pizzify.notification.infrastructure.persistence.repository.NotificationSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class NotificationQueryAdapter implements NotificationQueryGateway {

    private final NotificationJpaRepository repository;
    private final NotificationPersistenceMapper mapper;

    @Override
    public List<Notification> findByOrderId(final UUID orderId) {
        return repository.findByOrderIdOrderByCreatedAtDesc(orderId).stream().map(mapper::from).toList();
    }

    @Override
    public List<Notification> findAll(
        final NotificationStatus status,
        final NotificationChannel channel,
        final NotificationEvent event,
        final Instant from,
        final Instant to,
        final int page,
        final int size
    ) {
        final PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        final Specification<NotificationJpaEntity> spec = NotificationSpecifications.search(status, channel, event, from, to);
        return repository.findAll(spec, pageable)
            .map(mapper::from)
            .getContent();
    }

    @Override
    public long count(
        final NotificationStatus status,
        final NotificationChannel channel,
        final NotificationEvent event,
        final Instant from,
        final Instant to
    ) {
        return repository.count(NotificationSpecifications.search(status, channel, event, from, to));
    }
}
