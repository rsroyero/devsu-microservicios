package com.devsu.accounts.infrastructure.messaging;

import com.devsu.accounts.application.service.CustomerSyncService;
import com.devsu.accounts.domain.model.Customer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * Consumes the customer events of customer-service and updates the local copy of customers.
 *
 * <p>Events of the same customer arrive in order (they share the {@code customerId} key, so
 * they go to the same partition). Applying an event twice gives the same result, so a
 * redelivered message does no harm.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerEventListener {

    private final CustomerSyncService customerSyncService;
    private final JsonMapper jsonMapper;

    @KafkaListener(topics = "${messaging.topics.customer-events}")
    public void onMessage(String payload) {
        CustomerEventMessage event = jsonMapper.readValue(payload, CustomerEventMessage.class);

        switch (event.type()) {
            case "CUSTOMER_CREATED", "CUSTOMER_UPDATED" ->
                    customerSyncService.save(new Customer(event.customerId(), event.name()));
            case "CUSTOMER_DELETED" -> customerSyncService.delete(event.customerId());
            default -> log.warn("Ignoring customer event of unknown type {}", event.type());
        }
    }
}
