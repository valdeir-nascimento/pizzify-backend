package com.pizzify.customer.domain.aggregate;

import com.pizzify.customer.domain.enums.CustomerStatus;
import com.pizzify.customer.domain.valueobject.Email;
import com.pizzify.customer.domain.valueobject.Phone;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public final class CustomerBuilder {

    private CustomerId id;
    private String name;
    private Email email;
    private Phone phone;
    private CustomerStatus status;
    private List<DeliveryAddress> addresses;
    private Instant createdAt;
    private Instant updatedAt;

    CustomerBuilder() {
    }

    public CustomerBuilder id(final CustomerId id) {
        this.id = id;
        return this;
    }

    public CustomerBuilder name(final String name) {
        this.name = name;
        return this;
    }

    public CustomerBuilder email(final Email email) {
        this.email = email;
        return this;
    }

    public CustomerBuilder phone(final Phone phone) {
        this.phone = phone;
        return this;
    }

    public CustomerBuilder status(final CustomerStatus status) {
        this.status = status;
        return this;
    }

    public CustomerBuilder addresses(final List<DeliveryAddress> addresses) {
        this.addresses = addresses;
        return this;
    }

    public CustomerBuilder createdAt(final Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public CustomerBuilder updatedAt(final Instant updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public Customer build() {
        final List<DeliveryAddress> safeAddresses = addresses == null
            ? new ArrayList<>()
            : new ArrayList<>(addresses);
        return new Customer(
            id,
            name,
            email,
            phone,
            status,
            safeAddresses,
            createdAt,
            updatedAt
        );
    }
}
