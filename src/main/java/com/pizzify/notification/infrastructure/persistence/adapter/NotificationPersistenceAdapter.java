package com.pizzify.notification.infrastructure.persistence.adapter;

import com.pizzify.notification.domain.aggregate.Notification;
import com.pizzify.notification.domain.aggregate.NotificationId;
import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationEvent;
import com.pizzify.notification.domain.gateway.NotificationPersistenceGateway;
import com.pizzify.notification.infrastructure.persistence.entity.NotificationJpaEntity;
import com.pizzify.notification.infrastructure.persistence.mapper.NotificationPersistenceMapper;
import com.pizzify.notification.infrastructure.persistence.repository.NotificationJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class NotificationPersistenceAdapter implements NotificationPersistenceGateway {

    private final NotificationJpaRepository repository;
    private final NotificationPersistenceMapper mapper;

    @Override
    public Notification save(final Notification notification) {
        final NotificationJpaEntity entity = repository.findById(notification.getId().getValue())
            .map(managed -> {
                mapper.apply(notification, managed);
                return managed;
            })
            .orElseGet(() -> mapper.from(notification));
        repository.save(entity);
        return notification;
    }

    @Override
    public Optional<Notification> findById(final NotificationId id) {
        return repository.findById(id.getValue()).map(mapper::toDomain);
    }

    @Override
    public boolean existsForOrderEventChannel(
        final UUID orderId, final NotificationEvent event, final NotificationChannel channel) {
        return repository.existsForOrderEventChannel(orderId, event, channel);
    }
}
