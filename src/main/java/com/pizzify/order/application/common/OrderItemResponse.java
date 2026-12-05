package com.pizzify.order.application.common;

import com.pizzify.order.domain.aggregate.OrderItem;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponse(
    UUID productId,
    String productName,
    BigDecimal unitPrice,
    int quantity,
    BigDecimal subtotal
) {
    public static OrderItemResponse from(final OrderItem item) {
        return new OrderItemResponse(
            item.getProductId(),
            item.getProductName(),
            item.getUnitPrice().amount(),
            item.getQuantity(),
            item.getSubtotal().amount()
        );
    }
}
