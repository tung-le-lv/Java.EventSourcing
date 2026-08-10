package com.openmind.customer.domain.command;

import com.openmind.customer.domain.aggregate.CustomerId;
import jakarta.validation.constraints.NotBlank;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.LocalDate;

public record CreateCustomerCommand(
        @TargetAggregateIdentifier CustomerId id,
        String firstName,
        String lastName,
        String phoneNumber,
        @NotBlank String email,
        String address,
        String billingAddress,
        LocalDate dateOfBirth,
        String createdBy) {
}
