package com.devsu.customers.infrastructure.messaging;

import com.devsu.customers.application.port.CustomerEventPublisher;
import com.devsu.customers.domain.event.CustomerEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * Sends customer events to Kafka as JSON, keyed by {@code customerId} so the events of
 * a customer keep their order.
 *
 * <p>It is called after the change is saved. If Kafka fails, the change stays saved:
 * the error is logged and the event is lost.</p>
 */
@Slf4j
@Component
public class KafkaCustomerEventPublisher implements CustomerEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;
    private final String topic;

    public KafkaCustomerEventPublisher(KafkaTemplate<String, String> kafkaTemplate,
                                       JsonMapper jsonMapper,
                                       @Value("${messaging.topics.customer-events}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
        this.topic = topic;
    }

    @Override
    public void publish(CustomerEvent event) {
        try {
            kafkaTemplate.send(topic, event.customerId(), jsonMapper.writeValueAsString(event))
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            logLost(event, ex);
                        }
                    });
        } catch (RuntimeException ex) {
            logLost(event, ex);
        }
    }

    private static void logLost(CustomerEvent event, Throwable ex) {
        log.error("{} event for customer {} was not published: {}", event.type(), event.customerId(), ex.toString());
    }
}
