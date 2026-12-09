package com.devsu.customers.domain.event;

import com.devsu.customers.domain.model.Customer;

public record CustomerEvent(CustomerEventType type, String customerId, String name) {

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
        return new CustomerEvent(type, customer.getCustomerId(), customer.getName());
    }
}
