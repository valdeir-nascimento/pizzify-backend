package com.pizzify.delivery.support;

import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.delivery.domain.aggregate.Delivery;
import com.pizzify.delivery.domain.aggregate.DeliveryId;
import com.pizzify.delivery.domain.enums.DeliveryStatus;
import com.pizzify.delivery.domain.valueobject.CustomerContactSnapshot;
import com.pizzify.delivery.domain.valueobject.DeliveryAddressSnapshot;

import java.time.Instant;
import java.util.UUID;

/**
 * Test Data Builder do agregado {@link Delivery}: monta uma entrega já existente (reconstituída) com um
 * snapshot válido e marcos de tempo coerentes com o {@code status} escolhido, sobrescritos de forma fluente
 * só onde o teste se importa (ex.: {@code anEnRouteDelivery().build()}).
 */
public final class DeliveryTestDataBuilder {

    private DeliveryId id = DeliveryId.newId();
    private UUID orderId = UUID.randomUUID();
    private DeliveryAddressSnapshot address = defaultAddress();
    private CustomerContactSnapshot contact = defaultContact();
    private UUID courierId = null;
    private DeliveryStatus status = DeliveryStatus.AWAITING_DISPATCH;
    private String failureReason = null;
    private Instant openedAt = Instant.now();
    private Instant dispatchedAt = null;
    private Instant deliveredAt = null;
    private Instant failedAt = null;

    private DeliveryTestDataBuilder() {
    }

    public static DeliveryTestDataBuilder anAwaitingDispatchDelivery() {
        return new DeliveryTestDataBuilder();
    }

    public static DeliveryTestDataBuilder anEnRouteDelivery() {
        return new DeliveryTestDataBuilder().withStatus(DeliveryStatus.EN_ROUTE);
    }

    public static DeliveryTestDataBuilder aDeliveredDelivery() {
        return new DeliveryTestDataBuilder().withStatus(DeliveryStatus.DELIVERED);
    }

    public static DeliveryTestDataBuilder aFailedDelivery() {
        return new DeliveryTestDataBuilder().withStatus(DeliveryStatus.FAILED);
    }

    public static DeliveryAddressSnapshot defaultAddress() {
        return DeliveryAddressSnapshot.reconstitute(
            "Rua das Flores", "123", "Apto 4", "Centro", "São Paulo", "SP", "01001-000");
    }

    public static CustomerContactSnapshot defaultContact() {
        return CustomerContactSnapshot.reconstitute("Cliente Padrão", "11977776666");
    }

    public DeliveryTestDataBuilder withId(final DeliveryId id) {
        this.id = id;
        return this;
    }

    public DeliveryTestDataBuilder withOrderId(final UUID orderId) {
        this.orderId = orderId;
        return this;
    }

    public DeliveryTestDataBuilder withCourierId(final UUID courierId) {
        this.courierId = courierId;
        return this;
    }

    public DeliveryTestDataBuilder withAddress(final DeliveryAddressSnapshot address) {
        this.address = address;
        return this;
    }

    public DeliveryTestDataBuilder withContact(final CustomerContactSnapshot contact) {
        this.contact = contact;
        return this;
    }

    public DeliveryTestDataBuilder withFailureReason(final String failureReason) {
        this.failureReason = failureReason;
        return this;
    }

    public DeliveryTestDataBuilder withStatus(final DeliveryStatus status) {
        this.status = status;
        final Instant now = Instant.now();
        switch (status) {
            case AWAITING_DISPATCH -> {
                this.courierId = null;
                this.dispatchedAt = null;
                this.deliveredAt = null;
                this.failedAt = null;
                this.failureReason = null;
            }
            case EN_ROUTE -> {
                this.courierId = this.courierId == null ? UUID.randomUUID() : this.courierId;
                this.dispatchedAt = now;
                this.deliveredAt = null;
                this.failedAt = null;
                this.failureReason = null;
            }
            case DELIVERED -> {
                this.courierId = this.courierId == null ? UUID.randomUUID() : this.courierId;
                this.dispatchedAt = now;
                this.deliveredAt = now;
                this.failedAt = null;
                this.failureReason = null;
            }
            case FAILED -> {
                this.courierId = this.courierId == null ? UUID.randomUUID() : this.courierId;
                this.dispatchedAt = now;
                this.deliveredAt = null;
                this.failedAt = now;
                this.failureReason = this.failureReason == null ? "Cliente ausente" : this.failureReason;
            }
        }
        return this;
    }

    public Delivery build() {
        return Delivery.builder()
            .id(id)
            .orderId(orderId)
            .address(address)
            .contact(contact)
            .courierId(courierId)
            .status(status)
            .failureReason(failureReason)
            .openedAt(openedAt)
            .dispatchedAt(dispatchedAt)
            .deliveredAt(deliveredAt)
            .failedAt(failedAt)
            .build();
    }

    public DeliveryResponse buildResponse() {
        return DeliveryResponse.from(build());
    }
}
