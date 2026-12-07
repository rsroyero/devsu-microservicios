package com.devsu.customers.domain.event;

import com.devsu.customers.domain.model.Customer;

import java.time.Instant;
import java.util.UUID;

/**
 * Something that happened to a customer, shared with other microservices.
 *
 * <p>Every event carries the customer's current state (event-carried state transfer), so a
 * consumer can keep its own copy of the customer from the latest event alone, without calling
 * back this service. It only holds the data other services need: never the password.</p>
 *
 * <p>{@code eventId} is unique per event, so consumers can detect duplicates
 * (delivery is at-least-once).</p>
 */
public record CustomerEvent(
        String eventId,
        CustomerEventType type,
        Instant occurredAt,
        String customerId,
        String name,
        String identification,
        boolean active) {

    public static CustomerEvent created(Customer customer) {
        return of(CustomerEventType.CUSTOMER_CREATED, customer);
    }

    public static CustomerEvent updated(Customer customer) {
        return of(CustomerEventType.CUSTOMER_UPDATED, customer);
    }

    public static CustomerEvent deleted(Customer customer) {
        return of(CustomerEventType.CUSTOMER_DELETED, customer);
    }

    private static CustomerEvent of(CustomerEventType type, Customer customer) {
        return new CustomerEvent(
                UUID.randomUUID().toString(),
                type,
                Instant.now(),
                customer.getCustomerId(),
                customer.getName(),
                customer.getIdentification(),
                customer.isActive());
    }
}
