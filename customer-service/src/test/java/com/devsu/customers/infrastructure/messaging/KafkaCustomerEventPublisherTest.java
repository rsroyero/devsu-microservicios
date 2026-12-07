package com.devsu.customers.infrastructure.messaging;

import com.devsu.customers.domain.event.CustomerEvent;
import com.devsu.customers.domain.model.Customer;
import com.devsu.customers.domain.model.Gender;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.KafkaException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KafkaCustomerEventPublisherTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    private KafkaCustomerEventPublisher publisher;
    private CustomerEvent event;

    @BeforeEach
    void setUp() {
        publisher = new KafkaCustomerEventPublisher(kafkaTemplate, jsonMapper, "customer-events");
        Customer customer = Customer.restore(1L, "customer-1", "Jose Lema", Gender.MALE, 35,
                "1234567890", "Otavalo sn y principal", "098254785", "hashed:1234", true);
        event = CustomerEvent.created(customer);
    }

    @AfterEach
    void clearTransactionSynchronization() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    private static CompletableFuture<SendResult<String, String>> acknowledged() {
        return CompletableFuture.completedFuture(null);
    }

    @SuppressWarnings("unchecked")
    private ProducerRecord<String, String> sentRecord() {
        ArgumentCaptor<ProducerRecord<String, String>> captor = ArgumentCaptor.forClass(ProducerRecord.class);
        verify(kafkaTemplate).send(captor.capture());
        return captor.getValue();
    }

    @Test
    @DisplayName("sends the event keyed by customerId, with its type header and without the password")
    void sendsEventKeyedByCustomerId() {
        when(kafkaTemplate.send(any(ProducerRecord.class))).thenReturn(acknowledged());

        publisher.publish(event);

        ProducerRecord<String, String> record = sentRecord();
        assertThat(record.topic()).isEqualTo("customer-events");
        assertThat(record.key()).isEqualTo("customer-1");
        assertThat(new String(record.headers().lastHeader(KafkaCustomerEventPublisher.EVENT_TYPE_HEADER).value(),
                StandardCharsets.UTF_8)).isEqualTo("CUSTOMER_CREATED");

        JsonNode payload = jsonMapper.readTree(record.value());
        assertThat(payload.get("eventId").asString()).isEqualTo(event.eventId());
        assertThat(payload.get("customerId").asString()).isEqualTo("customer-1");
        assertThat(payload.get("occurredAt").isString()).isTrue();
        assertThat(payload.has("password")).isFalse();
    }

    @Test
    @DisplayName("inside a transaction, sends only after the commit")
    void sendsOnlyAfterCommit() {
        when(kafkaTemplate.send(any(ProducerRecord.class))).thenReturn(acknowledged());
        TransactionSynchronizationManager.initSynchronization();

        publisher.publish(event);
        verify(kafkaTemplate, never()).send(any(ProducerRecord.class));

        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
        assertThat(sentRecord().key()).isEqualTo("customer-1");
    }

    @Test
    @DisplayName("inside a transaction that rolls back, never sends")
    void neverSendsOnRollback() {
        TransactionSynchronizationManager.initSynchronization();

        publisher.publish(event);
        TransactionSynchronizationManager.getSynchronizations()
                .forEach(sync -> sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));

        verify(kafkaTemplate, never()).send(any(ProducerRecord.class));
    }

    @Test
    @DisplayName("a Kafka failure is logged, not thrown, because the change is already saved")
    void kafkaFailureDoesNotThrow() {
        when(kafkaTemplate.send(any(ProducerRecord.class))).thenThrow(new KafkaException("broker down"));

        assertThatCode(() -> publisher.publish(event)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("an asynchronous Kafka failure is logged, not thrown")
    void asyncKafkaFailureDoesNotThrow() {
        when(kafkaTemplate.send(any(ProducerRecord.class)))
                .thenReturn(CompletableFuture.failedFuture(new KafkaException("broker down")));

        assertThatCode(() -> publisher.publish(event)).doesNotThrowAnyException();
    }
}
