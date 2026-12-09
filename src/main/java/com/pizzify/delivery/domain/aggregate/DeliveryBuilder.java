package com.pizzify.delivery.domain.aggregate;

import com.pizzify.delivery.domain.enums.DeliveryStatus;
import com.pizzify.delivery.domain.valueobject.CustomerContactSnapshot;
import com.pizzify.delivery.domain.valueobject.DeliveryAddressSnapshot;

import java.time.Instant;
import java.util.UUID;

public final class DeliveryBuilder {

    private DeliveryId id;
    private UUID orderId;
    private DeliveryAddressSnapshot address;
    private CustomerContactSnapshot contact;
    private UUID courierId;
    private DeliveryStatus status;
    private String failureReason;
    private Instant openedAt;
    private Instant dispatchedAt;
    private Instant deliveredAt;
    private Instant failedAt;

    DeliveryBuilder() {
    }

    public DeliveryBuilder id(final DeliveryId id) {
        this.id = id;
        return this;
    }

    public DeliveryBuilder orderId(final UUID orderId) {
        this.orderId = orderId;
        return this;
    }

    public DeliveryBuilder address(final DeliveryAddressSnapshot address) {
        this.address = address;
        return this;
    }

    public DeliveryBuilder contact(final CustomerContactSnapshot contact) {
        this.contact = contact;
        return this;
    }

    public DeliveryBuilder courierId(final UUID courierId) {
        this.courierId = courierId;
        return this;
    }

    public DeliveryBuilder status(final DeliveryStatus status) {
        this.status = status;
        return this;
    }

    public DeliveryBuilder failureReason(final String failureReason) {
        this.failureReason = failureReason;
        return this;
    }

    public DeliveryBuilder openedAt(final Instant openedAt) {
        this.openedAt = openedAt;
        return this;
    }

    public DeliveryBuilder dispatchedAt(final Instant dispatchedAt) {
        this.dispatchedAt = dispatchedAt;
        return this;
    }

    public DeliveryBuilder deliveredAt(final Instant deliveredAt) {
        this.deliveredAt = deliveredAt;
        return this;
    }

    public DeliveryBuilder failedAt(final Instant failedAt) {
        this.failedAt = failedAt;
        return this;
    }

    public Delivery build() {
        return new Delivery(
            id,
            orderId,
            address,
            contact,
            courierId,
            status,
            failureReason,
            openedAt,
            dispatchedAt,
            deliveredAt,
            failedAt
        );
    }
}
