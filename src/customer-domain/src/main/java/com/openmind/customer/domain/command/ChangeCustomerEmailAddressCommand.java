package com.openmind.customer.domain.command;

import com.openmind.customer.domain.aggregate.CustomerId;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record ChangeCustomerEmailAddressCommand(
        @TargetAggregateIdentifier CustomerId id,
        String email) {
}
