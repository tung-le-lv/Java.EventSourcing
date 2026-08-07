package com.openmind.customer.api.config;

import com.openmind.customer.application.projection.CustomerProjection;
import com.openmind.customer.application.query.CustomerQueryHandler;
import com.openmind.customer.application.service.CustomerCommandService;
import com.openmind.customer.domain.aggregate.CustomerAggregate;
import com.openmind.customer.infrastructure.readmodel.CustomerReadModelRepository;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;

/**
 * {@link CustomerAggregate} carries Axon's {@code @Aggregate} stereotype, so Axon Spring Boot's
 * autoconfiguration discovers it via component scanning and wires its event-sourcing repository
 * and command handler subscription itself. {@link CustomerQueryHandler} and
 * {@link CustomerProjection} don't need any Axon-specific wiring either — Axon's autoconfiguration
 * automatically finds {@code @QueryHandler}/{@code @EventHandler} methods on any Spring bean, so
 * declaring them below is enough to subscribe them to the query bus / event bus.
 */
@Configuration
public class AxonConfig {

    @Bean
    public CustomerCommandService customerCommandService(CommandGateway commandGateway) {
        return new CustomerCommandService(commandGateway);
    }

    @Bean
    public CustomerQueryHandler customerQueryHandler(CustomerReadModelRepository customerReadModelRepository) {
        return new CustomerQueryHandler(customerReadModelRepository);
    }

    @Bean
    public CustomerProjection customerProjection(
            CustomerReadModelRepository customerReadModelRepository,
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${kafka.topic}") String topic) {
        return new CustomerProjection(customerReadModelRepository, kafkaTemplate, topic);
    }
}
