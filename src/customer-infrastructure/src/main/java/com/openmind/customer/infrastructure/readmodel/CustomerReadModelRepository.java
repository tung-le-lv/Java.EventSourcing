package com.openmind.customer.infrastructure.readmodel;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerReadModelRepository extends JpaRepository<CustomerReadModel, String> {
}
