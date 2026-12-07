package com.devsu.customers.domain.event;

/**
 * Lifecycle changes of a customer that other services are notified about.
 */
public enum CustomerEventType {
    CUSTOMER_CREATED,
    CUSTOMER_UPDATED,
    CUSTOMER_DELETED
}
