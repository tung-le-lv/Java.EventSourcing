package com.openmind.customer.api.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.avro.specific.SpecificRecordBase;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

/**
 * The original KafkaFlow producer used {@code JsonCoreSerializer} — plain JSON on the wire,
 * not Avro binary — even though the message shapes are generated from Avro schemas. This
 * config preserves that: {@code JsonSerializer} with the Avro-generated {@code schema}/
 * {@code specificData} bean properties suppressed so the payload is just the event fields.
 */
@Configuration
public class KafkaProducerConfig {

    @JsonIgnoreProperties({"schema", "specificData"})
    private interface AvroJsonMixin {
    }

    /**
     * Takes a {@code .copy()} of the app's shared (Spring Boot autoconfigured) {@code
     * ObjectMapper} rather than declaring a fresh {@code ObjectMapper} bean of its own —
     * declaring a second one here would satisfy Jackson autoconfiguration's
     * {@code @ConditionalOnMissingBean(ObjectMapper.class)} and suppress Boot's own bean
     * (with its nicer defaults, e.g. ISO date strings instead of {@code [1990,1,15]} arrays)
     * everywhere in the app, including in Spring MVC's JSON responses.
     */
    @Bean
    public ProducerFactory<String, Object> producerFactory(
            @Value("${spring.kafka.bootstrap-servers}") String bootstrapServers,
            ObjectMapper objectMapper) {
        ObjectMapper kafkaObjectMapper = objectMapper.copy();
        kafkaObjectMapper.addMixIn(SpecificRecordBase.class, AvroJsonMixin.class);

        Map<String, Object> configProps = new HashMap<>();
        configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);

        var factory = new DefaultKafkaProducerFactory<String, Object>(configProps);
        factory.setValueSerializer(new JsonSerializer<>(kafkaObjectMapper).noTypeInfo());
        return factory;
    }

    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate(ProducerFactory<String, Object> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }

    @Bean
    public NewTopic customerEventsTopic(@Value("${kafka.topic}") String topic) {
        return TopicBuilder.name(topic).partitions(1).replicas(1).build();
    }
}
