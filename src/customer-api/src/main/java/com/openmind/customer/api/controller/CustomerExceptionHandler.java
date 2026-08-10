package com.openmind.customer.api.controller;

import com.openmind.customer.domain.exception.EmailUnchangedException;
import org.axonframework.messaging.interceptors.JSR303ViolationException;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice(assignableTypes = CustomerController.class)
public class CustomerExceptionHandler {

    @ExceptionHandler(JSR303ViolationException.class)
    public ResponseEntity<String> handle(JSR303ViolationException e) {
        var message = e.getViolations().stream()
                .map(violation -> violation.getPropertyPath() + " " + violation.getMessage())
                .collect(Collectors.joining(", "));
        return ResponseEntity.badRequest().body(message);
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
