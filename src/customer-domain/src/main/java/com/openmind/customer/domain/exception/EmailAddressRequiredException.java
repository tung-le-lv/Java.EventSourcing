package com.openmind.customer.domain.exception;

public class EmailAddressRequiredException extends RuntimeException {

    public EmailAddressRequiredException() {
        super("Email address is required.");
    }
}
