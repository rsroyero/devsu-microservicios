package com.devsu.accounts.infrastructure.messaging;

import com.devsu.accounts.application.service.CustomerSyncService;
import com.devsu.accounts.domain.model.Customer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerEventListener {

    private final CustomerSyncService customerSyncService;
    private final JsonMapper jsonMapper;

    // A customer's events arrive in order (same key) and applying one twice is harmless.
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
