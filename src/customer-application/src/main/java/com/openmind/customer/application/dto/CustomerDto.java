package com.openmind.customer.application.dto;

import java.time.LocalDate;

public record CustomerDto(
        String id,
        String firstName,
        String lastName,
        String email,
        String address,
        String billingAddress,
        LocalDate dateOfBirth) {
}
