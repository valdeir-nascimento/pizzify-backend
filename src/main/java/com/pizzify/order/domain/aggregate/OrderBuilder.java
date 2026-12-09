package com.pizzify.order.domain.aggregate;

import com.pizzify.order.domain.enums.DeliveryType;
import com.pizzify.order.domain.enums.OrderStatus;
import com.pizzify.order.domain.valueobject.DeliveryAddressSnapshot;
import com.pizzify.order.domain.valueobject.Money;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public final class OrderBuilder {

    private OrderId id;
    private UUID customerId;
    private String customerName;
    private String customerPhone;
    private DeliveryType deliveryType;
    private DeliveryAddressSnapshot deliveryAddress;
    private List<OrderItem> items;
    private Money total;
    private OrderStatus status;
    private Instant createdAt;
    private Instant updatedAt;

    OrderBuilder() {
    }

    public OrderBuilder id(final OrderId id) {
        this.id = id;
        return this;
    }

    public OrderBuilder customerId(final UUID customerId) {
        this.customerId = customerId;
        return this;
    }

    public OrderBuilder customerName(final String customerName) {
        this.customerName = customerName;
        return this;
    }

    public OrderBuilder customerPhone(final String customerPhone) {
        this.customerPhone = customerPhone;
        return this;
    }

    public OrderBuilder deliveryType(final DeliveryType deliveryType) {
        this.deliveryType = deliveryType;
        return this;
    }

    public OrderBuilder deliveryAddress(final DeliveryAddressSnapshot deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
        return this;
    }

    public OrderBuilder items(final List<OrderItem> items) {
        this.items = items;
        return this;
    }

    public OrderBuilder total(final Money total) {
        this.total = total;
        return this;
    }

    public OrderBuilder status(final OrderStatus status) {
        this.status = status;
        return this;
    }

    public OrderBuilder createdAt(final Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public OrderBuilder updatedAt(final Instant updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public Order build() {
        final List<OrderItem> safeItems = items == null
            ? List.of()
            : Collections.unmodifiableList(new ArrayList<>(items));
        return new Order(
            id,
            customerId,
            customerName,
            customerPhone,
            deliveryType,
            deliveryAddress,
            safeItems,
            total,
            status,
            createdAt,
            updatedAt
        );
    }
}
