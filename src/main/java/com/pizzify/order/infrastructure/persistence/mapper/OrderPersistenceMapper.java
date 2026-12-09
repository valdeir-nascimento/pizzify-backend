package com.pizzify.order.infrastructure.persistence.mapper;

import com.pizzify.order.domain.aggregate.Order;
import com.pizzify.order.domain.aggregate.OrderId;
import com.pizzify.order.domain.aggregate.OrderItem;
import com.pizzify.order.domain.aggregate.OrderItemId;
import com.pizzify.order.domain.valueobject.DeliveryAddressSnapshot;
import com.pizzify.order.domain.valueobject.Money;
import com.pizzify.order.infrastructure.persistence.entity.OrderItemJpaEntity;
import com.pizzify.order.infrastructure.persistence.entity.OrderJpaEntity;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class OrderPersistenceMapper {

    public Order from(final OrderJpaEntity entity) {
        final List<OrderItem> items = entity.getItems().stream()
            .map(this::toDomainItem)
            .toList();
        final DeliveryAddressSnapshot address = entity.getAddrStreet() == null
            ? null
            : DeliveryAddressSnapshot.reconstitute(
            entity.getAddrStreet(),
            entity.getAddrNumber(),
            entity.getAddrComplement(),
            entity.getAddrDistrict(),
            entity.getAddrCity(),
            entity.getAddrState(),
            entity.getAddrZipCode());
        return Order.builder()
            .id(OrderId.of(entity.getId()))
            .customerId(entity.getCustomerId())
            .customerName(entity.getCustomerName())
            .customerPhone(entity.getCustomerPhone())
            .deliveryType(entity.getDeliveryType())
            .deliveryAddress(address)
            .items(items)
            .total(Money.ofTrusted(entity.getTotal()))
            .status(entity.getStatus())
            .createdAt(entity.getCreatedAt())
            .updatedAt(entity.getUpdatedAt())
            .build();
    }

    public OrderJpaEntity from(final Order order) {
        final OrderJpaEntity entity = new OrderJpaEntity();
        apply(order, entity);
        return entity;
    }

    public void apply(final Order order, final OrderJpaEntity entity) {
        entity.setId(order.getId().getValue());
        entity.setCustomerId(order.getCustomerId());
        entity.setCustomerName(order.getCustomerName());
        entity.setCustomerPhone(order.getCustomerPhone());
        entity.setDeliveryType(order.getDeliveryType());
        entity.setStatus(order.getStatus());
        entity.setTotal(order.getTotal().amount());
        applyAddress(order.getDeliveryAddress(), entity);
        entity.setCreatedAt(order.getCreatedAt());
        entity.setUpdatedAt(order.getUpdatedAt());

        reconcileItems(order, entity);
    }

    private void applyAddress(final DeliveryAddressSnapshot address, final OrderJpaEntity entity) {
        if (address == null) {
            entity.setAddrStreet(null);
            entity.setAddrNumber(null);
            entity.setAddrComplement(null);
            entity.setAddrDistrict(null);
            entity.setAddrCity(null);
            entity.setAddrState(null);
            entity.setAddrZipCode(null);
            return;
        }
        entity.setAddrStreet(address.street());
        entity.setAddrNumber(address.number());
        entity.setAddrComplement(address.complement());
        entity.setAddrDistrict(address.district());
        entity.setAddrCity(address.city());
        entity.setAddrState(address.state());
        entity.setAddrZipCode(address.zipCode());
    }

    private void reconcileItems(final Order order, final OrderJpaEntity entity) {
        final Map<UUID, OrderItemJpaEntity> existingById = new HashMap<>();
        for (final OrderItemJpaEntity existing : entity.getItems()) {
            existingById.put(existing.getId(), existing);
        }

        final Set<UUID> desiredIds = new HashSet<>();
        for (final OrderItem item : order.getItems()) {
            final UUID id = item.getId().getValue();
            desiredIds.add(id);

            OrderItemJpaEntity target = existingById.get(id);
            if (target == null) {
                target = new OrderItemJpaEntity();
                target.setId(id);
                target.setOrder(entity);
                entity.getItems().add(target);
            }
            applyItemFields(item, target);
        }

        entity.getItems().removeIf(existing -> !desiredIds.contains(existing.getId()));
    }

    private void applyItemFields(final OrderItem item, final OrderItemJpaEntity target) {
        target.setProductId(item.getProductId());
        target.setProductName(item.getProductName());
        target.setUnitPrice(item.getUnitPrice().amount());
        target.setQuantity(item.getQuantity());
        target.setSubtotal(item.getSubtotal().amount());
    }

    private OrderItem toDomainItem(final OrderItemJpaEntity entity) {
        return OrderItem.builder()
            .id(OrderItemId.of(entity.getId()))
            .productId(entity.getProductId())
            .productName(entity.getProductName())
            .unitPrice(Money.ofTrusted(entity.getUnitPrice()))
            .quantity(entity.getQuantity())
            .subtotal(Money.ofTrusted(entity.getSubtotal()))
            .build();
    }
}
