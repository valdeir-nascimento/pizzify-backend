package com.pizzify.kitchen.infrastructure.persistence.mapper;

import com.pizzify.kitchen.domain.aggregate.KitchenTicket;
import com.pizzify.kitchen.domain.aggregate.KitchenTicketId;
import com.pizzify.kitchen.domain.aggregate.TicketItem;
import com.pizzify.kitchen.domain.aggregate.TicketItemId;
import com.pizzify.kitchen.infrastructure.persistence.entity.KitchenTicketJpaEntity;
import com.pizzify.kitchen.infrastructure.persistence.entity.TicketItemJpaEntity;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Component
public class KitchenTicketPersistenceMapper {

    public KitchenTicket from(final KitchenTicketJpaEntity entity) {
        final List<TicketItem> items = entity.getItems().stream()
            .map(this::toDomainItem)
            .toList();
        return KitchenTicket.builder()
            .id(KitchenTicketId.of(entity.getId()))
            .orderId(entity.getOrderId())
            .items(items)
            .status(entity.getStatus())
            .openedAt(entity.getOpenedAt())
            .startedAt(entity.getStartedAt())
            .readyAt(entity.getReadyAt())
            .cancelledAt(entity.getCancelledAt())
            .build();
    }

    public KitchenTicketJpaEntity from(final KitchenTicket ticket) {
        final KitchenTicketJpaEntity entity = new KitchenTicketJpaEntity();
        apply(ticket, entity);
        return entity;
    }

    public void apply(final KitchenTicket ticket, final KitchenTicketJpaEntity entity) {
        entity.setId(ticket.getId().getValue());
        entity.setOrderId(ticket.getOrderId());
        entity.setStatus(ticket.getStatus());
        entity.setOpenedAt(ticket.getOpenedAt());
        entity.setStartedAt(ticket.getStartedAt());
        entity.setReadyAt(ticket.getReadyAt());
        entity.setCancelledAt(ticket.getCancelledAt());

        reconcileItems(ticket, entity);
    }

    private void reconcileItems(final KitchenTicket ticket, final KitchenTicketJpaEntity entity) {
        final Map<UUID, TicketItemJpaEntity> existingById = new HashMap<>();
        for (final TicketItemJpaEntity existing : entity.getItems()) {
            existingById.put(existing.getId(), existing);
        }

        final Set<UUID> desiredIds = new HashSet<>();
        for (final TicketItem item : ticket.getItems()) {
            final UUID id = item.getId().getValue();
            desiredIds.add(id);

            TicketItemJpaEntity target = existingById.get(id);
            if (target == null) {
                target = new TicketItemJpaEntity();
                target.setId(id);
                target.setTicket(entity);
                entity.getItems().add(target);
            }
            applyItemFields(item, target);
        }

        entity.getItems().removeIf(existing -> !desiredIds.contains(existing.getId()));
    }

    private void applyItemFields(final TicketItem item, final TicketItemJpaEntity target) {
        target.setProductId(item.getProductId());
        target.setProductName(item.getProductName());
        target.setQuantity(item.getQuantity());
    }

    private TicketItem toDomainItem(final TicketItemJpaEntity entity) {
        return TicketItem.builder()
            .id(TicketItemId.of(entity.getId()))
            .productId(entity.getProductId())
            .productName(entity.getProductName())
            .quantity(entity.getQuantity())
            .build();
    }
}
