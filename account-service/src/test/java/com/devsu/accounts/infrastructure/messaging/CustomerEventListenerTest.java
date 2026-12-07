package com.devsu.accounts.infrastructure.messaging;

import com.devsu.accounts.application.service.CustomerSyncService;
import com.devsu.accounts.domain.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.json.JsonMapper;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class CustomerEventListenerTest {

    @Mock
    private CustomerSyncService customerSyncService;

    private CustomerEventListener listener;

    @BeforeEach
    void setUp() {
        listener = new CustomerEventListener(customerSyncService, JsonMapper.builder().build());
    }

    private static String event(String type) {
        return "{\"type\":\"" + type + "\",\"customerId\":\"customer-1\",\"name\":\"Jose Lema\"}";
    }

    @ParameterizedTest
    @ValueSource(strings = {"CUSTOMER_CREATED", "CUSTOMER_UPDATED"})
    @DisplayName("a created or updated customer is saved in the local copy")
    void createdOrUpdatedCustomerIsSaved(String type) {
        listener.onMessage(event(type));

        verify(customerSyncService).save(new Customer("customer-1", "Jose Lema"));
    }

    @Test
    @DisplayName("a deleted customer is removed from the local copy")
    void deletedCustomerIsRemoved() {
        listener.onMessage(event("CUSTOMER_DELETED"));

        verify(customerSyncService).delete("customer-1");
    }

    @Test
    @DisplayName("an event of unknown type is ignored")
    void unknownEventIsIgnored() {
        listener.onMessage(event("CUSTOMER_MERGED"));

        verifyNoInteractions(customerSyncService);
    }
}
