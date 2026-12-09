package com.pizzify.order.support;

import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.domain.aggregate.Order;
import com.pizzify.order.domain.aggregate.OrderId;
import com.pizzify.order.domain.aggregate.OrderItem;
import com.pizzify.order.domain.aggregate.OrderItemId;
import com.pizzify.order.domain.enums.DeliveryType;
import com.pizzify.order.domain.enums.OrderStatus;
import com.pizzify.order.domain.valueobject.DeliveryAddressSnapshot;
import com.pizzify.order.domain.valueobject.Money;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Test Data Builder do agregado {@link Order}: monta um pedido já existente (reconstituído)
 * com valores padrão válidos, sobrescritos de forma fluente só onde o teste se importa
 * (ex.: {@code aDeliveryOrder().withStatus(PREPARING).build()}).
 */
public final class OrderTestDataBuilder {

    private OrderId id = OrderId.newId();
    private UUID customerId = UUID.randomUUID();
    private String customerName = "Maria Souza";
    private String customerPhone = "+55 11 99999-0000";
    private DeliveryType deliveryType = DeliveryType.DELIVERY;
    private DeliveryAddressSnapshot deliveryAddress = defaultAddress();
    private List<OrderItem> items = new ArrayList<>(List.of(defaultItem()));
    private OrderStatus status = OrderStatus.RECEIVED;
    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    private OrderTestDataBuilder() {
    }

    public static OrderTestDataBuilder aDeliveryOrder() {
        return new OrderTestDataBuilder();
    }

    public static OrderTestDataBuilder aPickupOrder() {
        return new OrderTestDataBuilder().pickup();
    }

    private static DeliveryAddressSnapshot defaultAddress() {
        return DeliveryAddressSnapshot.reconstitute(
            "Rua das Pizzas", "100", "Apto 12", "Centro", "Sao Paulo", "SP", "01001-000");
    }

    private static OrderItem defaultItem() {
        return OrderItem.builder()
            .id(OrderItemId.newId())
            .productId(UUID.randomUUID())
            .productName("Margherita")
            .unitPrice(Money.ofTrusted(new BigDecimal("39.90")))
            .quantity(2)
            .subtotal(Money.ofTrusted(new BigDecimal("79.80")))
            .build();
    }

    public OrderTestDataBuilder withId(final OrderId id) {
        this.id = id;
        return this;
    }

    public OrderTestDataBuilder withCustomerId(final UUID customerId) {
        this.customerId = customerId;
        return this;
    }

    public OrderTestDataBuilder withStatus(final OrderStatus status) {
        this.status = status;
        return this;
    }

    public OrderTestDataBuilder withItems(final List<OrderItem> items) {
        this.items = new ArrayList<>(items);
        return this;
    }

    public OrderTestDataBuilder delivery() {
        this.deliveryType = DeliveryType.DELIVERY;
        this.deliveryAddress = defaultAddress();
        return this;
    }

    public OrderTestDataBuilder pickup() {
        this.deliveryType = DeliveryType.PICKUP;
        this.deliveryAddress = null;
        return this;
    }

    public Order build() {
        final Money total = items.stream()
            .map(OrderItem::getSubtotal)
            .reduce(Money.zero(), Money::add);
        return Order.builder()
            .id(id)
            .customerId(customerId)
            .customerName(customerName)
            .customerPhone(customerPhone)
            .deliveryType(deliveryType)
            .deliveryAddress(deliveryAddress)
            .items(items)
            .total(total)
            .status(status)
            .createdAt(createdAt)
            .updatedAt(updatedAt)
            .build();
    }

    public OrderResponse buildResponse() {
        return OrderResponse.from(build());
    }
}
