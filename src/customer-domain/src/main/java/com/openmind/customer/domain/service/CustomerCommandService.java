package com.openmind.customer.domain.service;

import com.openmind.customer.domain.aggregate.CustomerId;
import com.openmind.customer.domain.command.ChangeCustomerEmailAddressCommand;
import com.openmind.customer.domain.command.CreateCustomerCommand;
import com.openmind.customer.domain.command.DeleteCustomerCommand;
import com.openmind.customer.domain.exception.EmailAddressRequiredException;
import com.openmind.customer.domain.exception.EmailUnchangedException;
import com.openmind.customer.domain.result.ChangeEmailResult;
import com.openmind.customer.domain.result.CreateCustomerResult;
import com.openmind.customer.domain.result.DeleteCustomerResult;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.modelling.command.AggregateNotFoundException;

import java.time.LocalDate;

/**
 * Thin wrapper around Axon's {@link CommandGateway} that translates Axon's exception-based
 * failure signalling (thrown validation exceptions, {@link AggregateNotFoundException} when
 * loading a nonexistent aggregate) back into the result-pattern-matching style the API layer
 * expects, mirroring the original EventFlow command handlers' return values.
 */
public class CustomerCommandService {

    private final CommandGateway commandGateway;

    public CustomerCommandService(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    public CreateCustomerResult createCustomer(
            String firstName,
            String lastName,
            String phoneNumber,
            String email,
            String address,
            String billingAddress,
            LocalDate dateOfBirth,
            String createdBy) {
        var id = CustomerId.newId();
        try {
            commandGateway.sendAndWait(new CreateCustomerCommand(
                    id, firstName, lastName, phoneNumber, email, address, billingAddress, dateOfBirth, createdBy));
            return new CreateCustomerResult.Success(id.asUuid());
        } catch (EmailAddressRequiredException e) {
            return new CreateCustomerResult.EmailAddressRequired();
        }
    }

    public DeleteCustomerResult deleteCustomer(CustomerId id, String deletedBy) {
        try {
            commandGateway.sendAndWait(new DeleteCustomerCommand(id, deletedBy));
            return new DeleteCustomerResult.Success(id.asUuid());
        } catch (AggregateNotFoundException e) {
            return new DeleteCustomerResult.CustomerNotFound();
        }
    }

    public ChangeEmailResult changeEmailAddress(CustomerId id, String email) {
        try {
            commandGateway.sendAndWait(new ChangeCustomerEmailAddressCommand(id, email));
            return new ChangeEmailResult.Success(id.asUuid());
        } catch (AggregateNotFoundException e) {
            return new ChangeEmailResult.CustomerNotFound();
        } catch (EmailUnchangedException e) {
            return new ChangeEmailResult.NewEmailMustBeDifferentFromTheCurrent();
        }
    }
}
