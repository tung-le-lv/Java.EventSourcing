package com.openmind.customer.api.controller;

import java.time.LocalDate;

public record CreateCustomerRequest(
        String firstName,
        String lastName,
        String phoneNumber,
        String email,
        String address,
        String billingAddress,
        LocalDate dateOfBirth) {
}
