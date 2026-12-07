package com.devsu.customers.application.port;

import com.devsu.customers.domain.event.CustomerEvent;

/**
 * Publishes customer events to other services. Implemented by the infrastructure layer.
 */
public interface CustomerEventPublisher {

    void publish(CustomerEvent event);
}
