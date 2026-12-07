package com.pizzify.delivery.application.common;

import com.pizzify.delivery.domain.valueobject.CustomerContactSnapshot;

public record CustomerContactResponse(String name, String phone) {

    public static CustomerContactResponse from(final CustomerContactSnapshot contact) {
        return new CustomerContactResponse(contact.name(), contact.phone());
    }
}
