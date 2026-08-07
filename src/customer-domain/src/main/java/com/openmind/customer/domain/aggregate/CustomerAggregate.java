package com.openmind.customer.domain.aggregate;

import com.openmind.customer.domain.command.ChangeCustomerEmailAddressCommand;
import com.openmind.customer.domain.command.CreateCustomerCommand;
import com.openmind.customer.domain.command.DeleteCustomerCommand;
import com.openmind.customer.domain.event.CustomerCreatedEvent;
import com.openmind.customer.domain.event.CustomerDeletedEvent;
import com.openmind.customer.domain.event.CustomerEmailChangedEvent;
import com.openmind.customer.domain.exception.EmailAddressRequiredException;
import com.openmind.customer.domain.exception.EmailUnchangedException;
import com.openmind.customer.domain.specification.ChangeEmailAddressSpecification;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.Instant;
import java.time.LocalDate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class CustomerAggregate {

    @AggregateIdentifier
    private String id;

    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String email;
    private String address;
    private String billingAddress;
    private LocalDate dateOfBirth;
    private Instant createdAt;
    private Instant deletedAt;
    private String actionUserId;

    protected CustomerAggregate() {
        // required by Axon for event replay
    }

    @CommandHandler
    public CustomerAggregate(CreateCustomerCommand command) {
        if (command.email() == null || command.email().isBlank()) {
            throw new EmailAddressRequiredException();
        }

        apply(new CustomerCreatedEvent(
                command.id().value(),
                command.firstName(),
                command.lastName(),
                command.phoneNumber(),
                command.email(),
                command.address(),
                command.billingAddress(),
                command.dateOfBirth(),
                Instant.now(),
                command.createdBy()));
    }

    @CommandHandler
    public void handle(DeleteCustomerCommand command) {
        apply(new CustomerDeletedEvent(id, Instant.now(), command.deletedBy()));
    }

    @CommandHandler
    public void handle(ChangeCustomerEmailAddressCommand command) {
        var specification = new ChangeEmailAddressSpecification(command.email());
        if (!specification.isSatisfiedBy(email)) {
            throw new EmailUnchangedException();
        }

        apply(new CustomerEmailChangedEvent(id, command.email()));
    }

    @EventSourcingHandler
    public void on(CustomerCreatedEvent event) {
        this.id = event.customerId();
        this.firstName = event.firstName();
        this.lastName = event.lastName();
        this.phoneNumber = event.phoneNumber();
        this.email = event.email();
        this.address = event.address();
        this.billingAddress = event.billingAddress();
        this.dateOfBirth = event.dateOfBirth();
        this.createdAt = event.createdAt();
        this.actionUserId = event.createdBy();
    }

    @EventSourcingHandler
    public void on(CustomerDeletedEvent event) {
        this.deletedAt = event.deletedAt();
        this.actionUserId = event.deletedBy();
    }

    @EventSourcingHandler
    public void on(CustomerEmailChangedEvent event) {
        this.email = event.email();
    }
}
