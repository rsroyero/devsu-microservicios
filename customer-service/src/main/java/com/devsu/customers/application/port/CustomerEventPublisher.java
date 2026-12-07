package com.devsu.customers.application.port;

import com.devsu.customers.domain.event.CustomerEvent;

/**
 * Publishes customer events to other services. Implemented by the infrastructure layer.
 *
 * <p>When called inside a transaction, the event is sent only if that transaction commits,
 * so other services never hear about a change that was rolled back.</p>
 */
public interface CustomerEventPublisher {

    void publish(CustomerEvent event);
}
