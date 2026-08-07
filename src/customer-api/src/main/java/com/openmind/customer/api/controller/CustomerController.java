package com.openmind.customer.api.controller;

import com.openmind.customer.application.dto.CustomerDto;
import com.openmind.customer.application.query.GetCustomerByIdQuery;
import com.openmind.customer.domain.aggregate.CustomerId;
import com.openmind.customer.domain.result.ChangeEmailResult;
import com.openmind.customer.domain.result.CreateCustomerResult;
import com.openmind.customer.domain.result.DeleteCustomerResult;
import com.openmind.customer.domain.service.CustomerCommandService;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/customer")
public class CustomerController {

    private final CustomerCommandService commandService;
    private final QueryGateway queryGateway;

    public CustomerController(CustomerCommandService commandService, QueryGateway queryGateway) {
        this.commandService = commandService;
        this.queryGateway = queryGateway;
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCustomer(@PathVariable UUID id) {
        var customer = queryGateway.query(new GetCustomerByIdQuery(CustomerId.of(id)), CustomerDto.class).join();

        if (customer == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(customer);
    }

    @PostMapping
    public ResponseEntity<?> createCustomer(@RequestBody CreateCustomerRequest request) {
        var result = commandService.createCustomer(
                request.firstName(),
                request.lastName(),
                request.phoneNumber(),
                request.email(),
                request.address(),
                request.billingAddress(),
                request.dateOfBirth(),
                "");

        return switch (result) {
            case CreateCustomerResult.EmailAddressRequired ignored ->
                    ResponseEntity.badRequest().body("Email address is required.");
            case CreateCustomerResult.Success success -> ResponseEntity.ok(success.customerId());
        };
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable UUID id) {
        var result = commandService.deleteCustomer(CustomerId.of(id), "");

        return switch (result) {
            case DeleteCustomerResult.CustomerNotFound ignored -> ResponseEntity.notFound().build();
            case DeleteCustomerResult.Success success -> ResponseEntity.ok(success.customerId());
        };
    }

    @PostMapping("/{id}/email")
    public ResponseEntity<?> updateCustomerEmail(@PathVariable UUID id, @RequestBody UpdateCustomerEmailRequest request) {
        if (request.email() == null || request.email().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        var result = commandService.changeEmailAddress(CustomerId.of(id), request.email());

        return switch (result) {
            case ChangeEmailResult.CustomerNotFound ignored ->
                    ResponseEntity.status(404).body("Customer not found.");
            case ChangeEmailResult.NewEmailMustBeDifferentFromTheCurrent ignored ->
                    ResponseEntity.status(422).body("New email must be different from the current email.");
            case ChangeEmailResult.Success ignored -> ResponseEntity.ok().build();
        };
    }
}
