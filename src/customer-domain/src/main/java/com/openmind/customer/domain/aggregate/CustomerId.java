package com.openmind.customer.domain.aggregate;

import java.util.Objects;
import java.util.UUID;

/**
 * Value type wrapping a customer's identity. Formats as {@code "customer-" + uuid},
 * mirroring EventFlow's {@code Identity<T>} string identifiers from the original .NET model.
 */
public final class CustomerId {

    private static final String PREFIX = "customer-";

    private final UUID uuid;

    private CustomerId(UUID uuid) {
        this.uuid = Objects.requireNonNull(uuid, "uuid must not be null");
    }

    public static CustomerId newId() {
        return new CustomerId(UUID.randomUUID());
    }

    public static CustomerId of(UUID uuid) {
        return new CustomerId(uuid);
    }

    public static CustomerId of(String value) {
        Objects.requireNonNull(value, "value must not be null");
        var raw = value.startsWith(PREFIX) ? value.substring(PREFIX.length()) : value;
        return new CustomerId(UUID.fromString(raw));
    }

    public UUID asUuid() {
        return uuid;
    }

    public String value() {
        return PREFIX + uuid;
    }

    /**
     * Axon's {@code AnnotationCommandTargetResolver} resolves the routing/target identifier
     * via {@code toString()}, so this must return the same value as {@link #value()}.
     */
    @Override
    public String toString() {
        return value();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof CustomerId other && uuid.equals(other.uuid);
    }

    @Override
    public int hashCode() {
        return uuid.hashCode();
    }
}
