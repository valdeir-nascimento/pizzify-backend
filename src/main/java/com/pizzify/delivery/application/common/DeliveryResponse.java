package com.pizzify.delivery.application.common;

import com.pizzify.delivery.domain.aggregate.Delivery;

import java.time.Instant;
import java.util.UUID;

public record DeliveryResponse(
    UUID id,
    UUID orderId,
    String status,
    UUID courierId,
    DeliveryAddressResponse address,
    CustomerContactResponse contact,
    String failureReason,
    Instant openedAt,
    Instant dispatchedAt,
    Instant deliveredAt,
    Instant failedAt
) {

    public static DeliveryResponse from(final Delivery delivery) {
        return new DeliveryResponse(
            delivery.getId().getValue(),
            delivery.getOrderId(),
            delivery.getStatus().name(),
            delivery.getCourierId(),
            DeliveryAddressResponse.from(delivery.getAddress()),
            CustomerContactResponse.from(delivery.getContact()),
            delivery.getFailureReason(),
            delivery.getOpenedAt(),
            delivery.getDispatchedAt(),
            delivery.getDeliveredAt(),
            delivery.getFailedAt()
        );
    }
}
