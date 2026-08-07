package com.openmind.customer.application.projection;

import com.openmind.customer.domain.aggregate.CustomerId;
import com.openmind.customer.domain.event.CustomerCreatedEvent;
import com.openmind.customer.domain.event.CustomerDeletedEvent;
import com.openmind.customer.domain.event.CustomerEmailChangedEvent;
import com.openmind.customer.infrastructure.readmodel.CustomerReadModel;
import com.openmind.customer.infrastructure.readmodel.CustomerReadModelRepository;
import com.openmind.customer.integration.events.CustomerCreated;
import com.openmind.customer.integration.events.CustomerDeleted;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;

/**
 * Projects domain events into the {@link CustomerReadModel} and publishes integration events
 * to Kafka. Runs on Axon's default async {@code TrackingEventProcessor}, so it catches up on a
 * separate thread rather than as part of the command dispatch — a {@code GET} immediately after
 * a {@code POST} can briefly see a stale or missing read model, and a failure here doesn't roll
 * back the aggregate's already-committed events.
 *
 * <p>Named explicitly (rather than relying on Axon's default package-derived processing group
 * name) so its threading/consistency mode can be configured independently of other handlers.
 */
@ProcessingGroup("customer-projection")
public class CustomerProjection {

    private static final Logger log = LoggerFactory.getLogger(CustomerProjection.class);

    private final CustomerReadModelRepository repository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic;

    public CustomerProjection(CustomerReadModelRepository repository, KafkaTemplate<String, Object> kafkaTemplate, String topic) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @EventHandler
    public void on(CustomerCreatedEvent event) {
        var readModel = new CustomerReadModel(
                event.customerId(),
                event.firstName(),
                event.lastName(),
                event.phoneNumber(),
                event.email(),
                event.address(),
                event.billingAddress(),
                event.dateOfBirth(),
                event.createdAt(),
                event.createdBy());
        repository.save(readModel);

        var integrationEvent = CustomerCreated.newBuilder()
                .setId(CustomerId.of(event.customerId()).asUuid())
                .setFirstName(event.firstName())
                .setLastName(event.lastName())
                .setPhoneNumber(event.phoneNumber())
                .setAddress(event.address())
                .setBillingAddress(event.billingAddress())
                .setEmail(event.email())
                .setCreatedAt(event.createdAt())
                .build();

        kafkaTemplate.send(topic, event.customerId(), integrationEvent);

        log.info("Successfully published CustomerCreated event with CustomerId: {}", event.customerId());
    }

    @EventHandler
    public void on(CustomerDeletedEvent event) {
        repository.deleteById(event.customerId());

        var integrationEvent = CustomerDeleted.newBuilder()
                .setId(CustomerId.of(event.customerId()).asUuid())
                .setDeletedAt(event.deletedAt())
                .build();

        kafkaTemplate.send(topic, event.customerId(), integrationEvent);

        log.info("Successfully published CustomerDeleted event with CustomerId: {}", event.customerId());
    }

    @EventHandler
    public void on(CustomerEmailChangedEvent event) {
        repository.findById(event.customerId()).ifPresent(readModel -> {
            readModel.changeEmail(event.email());
            repository.save(readModel);
        });
    }
}
