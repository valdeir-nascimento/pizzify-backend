package com.pizzify.order.infrastructure.persistence.adapter;

import com.pizzify.order.domain.aggregate.Order;
import com.pizzify.order.domain.aggregate.OrderId;
import com.pizzify.order.domain.enums.OrderStatus;
import com.pizzify.order.domain.gateway.OrderPersistenceGateway;
import com.pizzify.order.domain.gateway.OrderQueryGateway;
import com.pizzify.order.infrastructure.persistence.entity.OrderJpaEntity;
import com.pizzify.order.infrastructure.persistence.mapper.OrderPersistenceMapper;
import com.pizzify.order.infrastructure.persistence.repository.OrderJpaRepository;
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
public class OrderRepositoryAdapter implements OrderPersistenceGateway, OrderQueryGateway {

    private final OrderJpaRepository orderJpaRepository;
    private final OrderPersistenceMapper mapper;

    @Override
    public Order save(final Order order) {
        // Carrega a entidade gerenciada quando já existe (preservando a @Version para o lock otimista)
        // e cria uma nova quando não existe — o JPA decide insert/update sozinho, sem flag no domínio.
        final OrderJpaEntity entity = orderJpaRepository.findById(order.getId().getValue())
            .map(managed -> {
                mapper.apply(order, managed);
                return managed;
            })
            .orElseGet(() -> mapper.from(order));
        orderJpaRepository.save(entity);
        return order;
    }

    @Override
    public Optional<Order> findById(final OrderId id) {
        return orderJpaRepository.findById(id.getValue()).map(mapper::from);
    }

    @Override
    public List<Order> findAll(final UUID customerId, final OrderStatus status, final int page, final int size) {
        final PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        final Page<OrderJpaEntity> result = orderJpaRepository.search(customerId, status, pageable);
        return result.map(mapper::from).getContent();
    }

    @Override
    public long count(final UUID customerId, final OrderStatus status) {
        return orderJpaRepository.countSearch(customerId, status);
    }

    @Override
    public List<Order> findCreatedBetween(final Instant from, final Instant to) {
        return orderJpaRepository.findCreatedBetween(from, to).stream()
            .map(mapper::from)
            .toList();
    }
}
