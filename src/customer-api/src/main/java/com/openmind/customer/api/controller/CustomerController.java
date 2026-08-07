package com.openmind.customer.api.controller;

import com.openmind.customer.application.dto.CustomerDto;
import com.openmind.customer.application.query.GetCustomerByIdQuery;
import com.openmind.customer.application.service.CustomerCommandService;
import com.openmind.customer.domain.aggregate.CustomerId;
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
        var id = commandService.createCustomer(
                request.firstName(),
                request.lastName(),
                request.phoneNumber(),
                request.email(),
                request.address(),
                request.billingAddress(),
                request.dateOfBirth(),
                "");

        return ResponseEntity.ok(id.asUuid());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable UUID id) {
        commandService.deleteCustomer(CustomerId.of(id), "");
        return ResponseEntity.ok(id);
    }

    @PostMapping("/{id}/email")
    public ResponseEntity<?> updateCustomerEmail(@PathVariable UUID id, @RequestBody UpdateCustomerEmailRequest request) {
        if (request.email() == null || request.email().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        commandService.changeEmailAddress(CustomerId.of(id), request.email());
        return ResponseEntity.ok().build();
    }
}
