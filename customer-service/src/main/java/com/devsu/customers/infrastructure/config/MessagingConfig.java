package com.devsu.customers.infrastructure.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Kafka topics owned by this service.
 */
@Configuration
public class MessagingConfig {

    /**
     * Compacted: Kafka keeps at least the latest event of each customer (key = customerId)
     * forever, so a consumer can rebuild its copy of every customer by reading the topic
     * from the beginning. Three partitions allow up to three parallel consumers; one replica
     * only because the local setup has a single broker.
     */
    @Bean
    public NewTopic customerEventsTopic(@Value("${messaging.topics.customer-events}") String topic) {
        return TopicBuilder.name(topic)
                .partitions(3)
                .replicas(1)
                .compact()
                .build();
    }
}
