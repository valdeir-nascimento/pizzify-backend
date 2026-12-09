package com.pizzify.delivery.domain.aggregate;

public final class CourierBuilder {

    private CourierId id;
    private String name;
    private String phone;
    private boolean active;

    CourierBuilder() {
    }

    public CourierBuilder id(final CourierId id) {
        this.id = id;
        return this;
    }

    public CourierBuilder name(final String name) {
        this.name = name;
        return this;
    }

    public CourierBuilder phone(final String phone) {
        this.phone = phone;
        return this;
    }

    public CourierBuilder active(final boolean active) {
        this.active = active;
        return this;
    }

    public Courier build() {
        return new Courier(id, name, phone, active);
    }
}
