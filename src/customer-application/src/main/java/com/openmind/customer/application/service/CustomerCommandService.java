package com.openmind.customer.application.service;

import java.time.LocalDate;

import org.axonframework.commandhandling.gateway.CommandGateway;

import com.openmind.customer.domain.aggregate.CustomerId;
import com.openmind.customer.domain.command.ChangeCustomerEmailAddressCommand;
import com.openmind.customer.domain.command.CreateCustomerCommand;
import com.openmind.customer.domain.command.DeleteCustomerCommand;

/**
 * Thin wrapper around Axon's {@link CommandGateway}. Failures (domain validation exceptions
 * thrown by {@code CustomerAggregate}, or Axon's own {@code AggregateNotFoundException}) are
 * left to propagate to the caller rather than translated here.
 */
public class CustomerCommandService {

    private final CommandGateway commandGateway;

    public CustomerCommandService(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    public CustomerId createCustomer(
            String firstName,
            String lastName,
            String phoneNumber,
            String email,
            String address,
            String billingAddress,
            LocalDate dateOfBirth,
            String createdBy) {
        var id = CustomerId.newId();

        commandGateway.sendAndWait(new CreateCustomerCommand(
                id, firstName, lastName, phoneNumber, email, address, billingAddress, dateOfBirth, createdBy));
        
        return id;
    }

    public void deleteCustomer(CustomerId id, String deletedBy) {
        commandGateway.sendAndWait(new DeleteCustomerCommand(id, deletedBy));
    }

    public void changeEmailAddress(CustomerId id, String email) {
        commandGateway.sendAndWait(new ChangeCustomerEmailAddressCommand(id, email));
    }
}
