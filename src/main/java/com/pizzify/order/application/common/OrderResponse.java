package com.pizzify.order.application.common;

import com.pizzify.order.domain.aggregate.Order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
    UUID id,
    UUID customerId,
    String customerName,
    String customerPhone,
    String deliveryType,
    DeliveryAddressResponse deliveryAddress,
    List<OrderItemResponse> items,
    BigDecimal total,
    String status,
    Instant createdAt,
    Instant updatedAt
) {

    public static OrderResponse from(final Order order) {
        final List<OrderItemResponse> items = order.getItems().stream()
            .map(OrderItemResponse::from)
            .toList();
        final DeliveryAddressResponse address = order.getDeliveryAddress() == null
            ? null
            : DeliveryAddressResponse.from(order.getDeliveryAddress());
        return new OrderResponse(
            order.getId().getValue(),
            order.getCustomerId(),
            order.getCustomerName(),
            order.getCustomerPhone(),
            order.getDeliveryType().name(),
            address,
            items,
            order.getTotal().amount(),
            order.getStatus().name(),
            order.getCreatedAt(),
            order.getUpdatedAt());
    }
}
