package com.openmind.customer.domain.result;

import java.util.UUID;

public sealed interface ChangeEmailResult {

    record Success(UUID customerId) implements ChangeEmailResult {
    }

    record CustomerNotFound() implements ChangeEmailResult {
    }

    record NewEmailMustBeDifferentFromTheCurrent() implements ChangeEmailResult {
    }
}
