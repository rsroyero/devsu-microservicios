package com.devsu.customers.application.port;

import com.devsu.customers.domain.event.CustomerEvent;

public interface CustomerEventPublisher {

    void publish(CustomerEvent event);
}
