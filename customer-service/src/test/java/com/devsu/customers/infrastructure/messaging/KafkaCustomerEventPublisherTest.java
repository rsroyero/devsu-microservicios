package com.devsu.customers.infrastructure.messaging;

import com.devsu.customers.domain.event.CustomerEvent;
import com.devsu.customers.domain.model.Customer;
import com.devsu.customers.domain.model.Gender;
import org.apache.kafka.common.KafkaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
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

    @Test
    @DisplayName("sends the event as JSON keyed by customerId, without the password")
    void sendsEventKeyedByCustomerId() {
        when(kafkaTemplate.send(anyString(), anyString(), anyString()))
                .thenReturn(CompletableFuture.<SendResult<String, String>>completedFuture(null));

        publisher.publish(event);

        ArgumentCaptor<String> payload = ArgumentCaptor.forClass(String.class);
        verify(kafkaTemplate).send(eq("customer-events"), eq("customer-1"), payload.capture());
        JsonNode json = jsonMapper.readTree(payload.getValue());
        assertThat(json.get("type").asString()).isEqualTo("CUSTOMER_CREATED");
        assertThat(json.get("customerId").asString()).isEqualTo("customer-1");
        assertThat(json.get("name").asString()).isEqualTo("Jose Lema");
        assertThat(json.has("password")).isFalse();
    }

    @Test
    @DisplayName("a Kafka failure is logged, not thrown, because the change is already saved")
    void kafkaFailureDoesNotThrow() {
        when(kafkaTemplate.send(anyString(), anyString(), anyString())).thenThrow(new KafkaException("broker down"));

        assertThatCode(() -> publisher.publish(event)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("an asynchronous Kafka failure is logged, not thrown")
    void asyncKafkaFailureDoesNotThrow() {
        when(kafkaTemplate.send(anyString(), anyString(), anyString()))
                .thenReturn(CompletableFuture.failedFuture(new KafkaException("broker down")));

        assertThatCode(() -> publisher.publish(event)).doesNotThrowAnyException();
    }
}
