package com.devsu.customers.infrastructure.messaging;

import com.devsu.customers.application.port.CustomerEventPublisher;
import com.devsu.customers.domain.event.CustomerEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;

/**
 * Sends customer events to Kafka once the business transaction has committed.
 *
 * <ul>
 *   <li>After commit: an event is never sent for a change that was rolled back.</li>
 *   <li>The message key is the {@code customerId}, so the events of a customer
 *       go to the same partition and keep their order.</li>
 *   <li>If Kafka fails at that moment, the change is already saved: the error is logged and
 *       the event is lost (no retry). This trade-off was accepted in favour of simplicity
 *       over a transactional outbox.</li>
 * </ul>
 */
@Slf4j
@Component
public class KafkaCustomerEventPublisher implements CustomerEventPublisher {

    static final String EVENT_TYPE_HEADER = "eventType";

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
        // Built now, inside the transaction: a serialization error still rolls the change back.
        ProducerRecord<String, String> record = toRecord(event);

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    send(record, event);
                }
            });
        } else {
            send(record, event);
        }
    }

    private ProducerRecord<String, String> toRecord(CustomerEvent event) {
        ProducerRecord<String, String> record =
                new ProducerRecord<>(topic, event.customerId(), jsonMapper.writeValueAsString(event));
        record.headers().add(EVENT_TYPE_HEADER, event.type().name().getBytes(StandardCharsets.UTF_8));
        return record;
    }

    /**
     * Never throws: the change is already committed, so a Kafka failure must not
     * turn a successful request into an error response.
     */
    private void send(ProducerRecord<String, String> record, CustomerEvent event) {
        try {
            kafkaTemplate.send(record).whenComplete((result, ex) -> {
                if (ex != null) {
                    logLost(event, ex);
                }
            });
        } catch (RuntimeException ex) {
            logLost(event, ex);
        }
    }

    private static void logLost(CustomerEvent event, Throwable ex) {
        log.error("Customer event {} ({}) for customer {} was not published: {}",
                event.eventId(), event.type(), event.customerId(), ex.toString());
    }
}
