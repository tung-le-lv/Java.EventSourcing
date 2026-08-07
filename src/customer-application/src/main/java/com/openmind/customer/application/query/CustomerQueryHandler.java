package com.openmind.customer.application.query;

import com.openmind.customer.application.dto.CustomerDto;
import com.openmind.customer.application.mapper.CustomerMapper;
import com.openmind.customer.infrastructure.readmodel.CustomerReadModelRepository;
import org.axonframework.queryhandling.QueryHandler;

public class CustomerQueryHandler {

    private final CustomerReadModelRepository repository;

    public CustomerQueryHandler(CustomerReadModelRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public CustomerDto handle(GetCustomerByIdQuery query) {
        return repository.findById(query.customerId().value())
                .map(CustomerMapper::toDto)
                .orElse(null);
    }
}
