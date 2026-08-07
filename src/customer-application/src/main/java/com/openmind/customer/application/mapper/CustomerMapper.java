package com.openmind.customer.application.mapper;

import com.openmind.customer.application.dto.CustomerDto;
import com.openmind.customer.infrastructure.readmodel.CustomerReadModel;

public final class CustomerMapper {

    private CustomerMapper() {
    }

    public static CustomerDto toDto(CustomerReadModel readModel) {
        return new CustomerDto(
                readModel.getId(),
                readModel.getFirstName(),
                readModel.getLastName(),
                readModel.getEmail(),
                readModel.getAddress(),
                readModel.getBillingAddress(),
                readModel.getDateOfBirth());
    }
}
