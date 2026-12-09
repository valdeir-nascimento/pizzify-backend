package com.pizzify.delivery.support;

import com.pizzify.delivery.application.common.CourierResponse;
import com.pizzify.delivery.domain.aggregate.Courier;
import com.pizzify.delivery.domain.aggregate.CourierId;

/**
 * Test Data Builder do agregado {@link Courier}: monta um entregador já existente (reconstituído) com
 * valores padrão válidos, sobrescritos de forma fluente só onde o teste se importa
 * (ex.: {@code anInactiveCourier().build()}).
 */
public final class CourierTestDataBuilder {

    private CourierId id = CourierId.newId();
    private String name = "Entregador Padrão";
    private String phone = "11988887777";
    private boolean active = true;

    private CourierTestDataBuilder() {
    }

    public static CourierTestDataBuilder anActiveCourier() {
        return new CourierTestDataBuilder();
    }

    public static CourierTestDataBuilder anInactiveCourier() {
        return new CourierTestDataBuilder().withActive(false);
    }

    public CourierTestDataBuilder withId(final CourierId id) {
        this.id = id;
        return this;
    }

    public CourierTestDataBuilder withName(final String name) {
        this.name = name;
        return this;
    }

    public CourierTestDataBuilder withPhone(final String phone) {
        this.phone = phone;
        return this;
    }

    public CourierTestDataBuilder withActive(final boolean active) {
        this.active = active;
        return this;
    }

    public Courier build() {
        return Courier.builder()
            .id(id)
            .name(name)
            .phone(phone)
            .active(active)
            .build();
    }

    public CourierResponse buildResponse() {
        return CourierResponse.from(build());
    }
}
