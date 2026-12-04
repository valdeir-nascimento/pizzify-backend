package com.pizzify.customer.application.common;

import com.pizzify.customer.domain.aggregate.Customer;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CustomerResponse(
    UUID id,
    String name,
    String email,
    String phone,
    String status,
    List<AddressResponse> addresses,
    Instant createdAt,
    Instant updatedAt) {

    public static CustomerResponse from(Customer customer) {
        List<AddressResponse> addresses = customer.getAddresses().stream()
            .map(AddressResponse::from)
            .toList();
        return new CustomerResponse(
            customer.getId().getValue(),
            customer.getName(),
            customer.getEmail().value(),
            customer.getPhone().value(),
            customer.getStatus().name(),
            addresses,
            customer.getCreatedAt(),
            customer.getUpdatedAt());
    }
}
