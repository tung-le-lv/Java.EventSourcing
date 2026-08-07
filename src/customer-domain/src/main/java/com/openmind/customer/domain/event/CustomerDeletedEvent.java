package com.openmind.customer.domain.event;

import java.time.Instant;

public record CustomerDeletedEvent(
        String customerId,
        Instant deletedAt,
        String deletedBy) {
}
