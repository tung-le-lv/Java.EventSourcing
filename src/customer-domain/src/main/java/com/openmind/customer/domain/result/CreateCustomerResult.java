package com.openmind.customer.domain.result;

import java.util.UUID;

public sealed interface CreateCustomerResult {

    record Success(UUID customerId) implements CreateCustomerResult {
    }

    record EmailAddressRequired() implements CreateCustomerResult {
    }
}
