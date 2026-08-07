package com.openmind.customer.domain.command;

import com.openmind.customer.domain.aggregate.CustomerId;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record DeleteCustomerCommand(
        @TargetAggregateIdentifier CustomerId id,
        String deletedBy) {
}
