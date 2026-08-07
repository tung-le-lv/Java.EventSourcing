package com.openmind.customer.domain.event;

public record CustomerEmailChangedEvent(
        String customerId,
        String email) {
}
