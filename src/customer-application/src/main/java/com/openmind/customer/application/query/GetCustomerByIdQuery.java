package com.openmind.customer.application.query;

import com.openmind.customer.domain.aggregate.CustomerId;

public record GetCustomerByIdQuery(CustomerId customerId) {
}
