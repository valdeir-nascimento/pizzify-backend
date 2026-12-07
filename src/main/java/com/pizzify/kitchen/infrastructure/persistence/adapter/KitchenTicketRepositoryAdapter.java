package com.pizzify.kitchen.infrastructure.persistence.adapter;

import com.pizzify.kitchen.domain.aggregate.KitchenTicket;
import com.pizzify.kitchen.domain.aggregate.KitchenTicketId;
import com.pizzify.kitchen.domain.enums.ProductionStatus;
import com.pizzify.kitchen.domain.gateway.KitchenTicketPersistenceGateway;
import com.pizzify.kitchen.domain.gateway.KitchenTicketQueryGateway;
import com.pizzify.kitchen.domain.gateway.view.KitchenProductionRow;
import com.pizzify.kitchen.infrastructure.persistence.entity.KitchenTicketJpaEntity;
import com.pizzify.kitchen.infrastructure.persistence.mapper.KitchenTicketPersistenceMapper;
import com.pizzify.kitchen.infrastructure.persistence.repository.KitchenTicketJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class KitchenTicketRepositoryAdapter implements KitchenTicketPersistenceGateway, KitchenTicketQueryGateway {

    private final KitchenTicketJpaRepository kitchenTicketJpaRepository;
    private final KitchenTicketPersistenceMapper mapper;

    @Override
    public KitchenTicket save(final KitchenTicket ticket) {
        final KitchenTicketJpaEntity entity = kitchenTicketJpaRepository.findById(ticket.getId().getValue())
            .map(managed -> {
                mapper.apply(ticket, managed);
                return managed;
            })
            .orElseGet(() -> mapper.from(ticket));
        kitchenTicketJpaRepository.save(entity);
        return ticket;
    }

    @Override
    public Optional<KitchenTicket> findById(final KitchenTicketId id) {
        return kitchenTicketJpaRepository.findById(id.getValue()).map(mapper::from);
    }

    @Override
    public Optional<KitchenTicket> findByOrderId(final UUID orderId) {
        return kitchenTicketJpaRepository.findByOrderId(orderId).map(mapper::from);
    }

    @Override
    public boolean existsByOrderId(final UUID orderId) {
        return kitchenTicketJpaRepository.existsByOrderId(orderId);
    }

    @Override
    public List<KitchenTicket> findQueue(final ProductionStatus status, final int page, final int size) {
        final PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "openedAt"));
        final Page<KitchenTicketJpaEntity> result = kitchenTicketJpaRepository.searchQueue(status, pageable);
        return result.map(mapper::from).getContent();
    }

    @Override
    public long count(final ProductionStatus status) {
        return kitchenTicketJpaRepository.countQueue(status);
    }

    @Override
    public List<KitchenProductionRow> findOpenedBetween(final Instant from, final Instant to) {
        return kitchenTicketJpaRepository.findOpenedBetween(from, to);
    }
}
