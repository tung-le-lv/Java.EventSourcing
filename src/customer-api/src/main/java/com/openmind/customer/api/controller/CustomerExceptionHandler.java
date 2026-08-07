package com.openmind.customer.api.controller;

import com.openmind.customer.domain.exception.EmailAddressRequiredException;
import com.openmind.customer.domain.exception.EmailUnchangedException;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = CustomerController.class)
public class CustomerExceptionHandler {

    @ExceptionHandler(EmailAddressRequiredException.class)
    public ResponseEntity<String> handle(EmailAddressRequiredException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }

    @ExceptionHandler(EmailUnchangedException.class)
    public ResponseEntity<String> handle(EmailUnchangedException e) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
    }

    @ExceptionHandler(AggregateNotFoundException.class)
    public ResponseEntity<String> handle(AggregateNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found.");
    }
}
