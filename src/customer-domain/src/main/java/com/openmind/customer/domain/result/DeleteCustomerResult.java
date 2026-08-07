package com.openmind.customer.domain.result;

import java.util.UUID;

public sealed interface DeleteCustomerResult {

    record Success(UUID customerId) implements DeleteCustomerResult {
    }

    record CustomerNotFound() implements DeleteCustomerResult {
    }
}
