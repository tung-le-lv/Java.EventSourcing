package com.openmind.customer.api;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Component/entity scanning is widened to the {@code com.openmind.customer} root because
 * the domain/application/infrastructure modules are sibling packages, not sub-packages of
 * {@code com.openmind.customer.api}. The Axon event-store JPA entities also need explicit
 * entity scanning since they live outside our own packages entirely.
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.openmind.customer")
@EnableJpaRepositories(basePackages = "com.openmind.customer.infrastructure.readmodel")
@EntityScan(basePackages = {
        "com.openmind.customer.infrastructure.readmodel",
        "org.axonframework.eventsourcing.eventstore.jpa",
        "org.axonframework.eventhandling.tokenstore.jpa"
})
public class CustomerApiApplication {

    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        SpringApplication.run(CustomerApiApplication.class, args);
    }
}
