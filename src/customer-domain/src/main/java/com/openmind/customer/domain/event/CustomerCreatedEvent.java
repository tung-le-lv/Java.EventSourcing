package com.openmind.customer.domain.event;

import java.time.Instant;
import java.time.LocalDate;

public record CustomerCreatedEvent(
        String customerId,
        String firstName,
        String lastName,
        String phoneNumber,
        String email,
        String address,
        String billingAddress,
        LocalDate dateOfBirth,
        Instant createdAt,
        String createdBy) {
}
