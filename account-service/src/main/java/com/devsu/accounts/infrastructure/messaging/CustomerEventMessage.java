package com.devsu.accounts.infrastructure.messaging;

/**
 * JSON message published by customer-service on the customer events topic.
 *
 * @param type CUSTOMER_CREATED, CUSTOMER_UPDATED or CUSTOMER_DELETED
 */
public record CustomerEventMessage(String type, String customerId, String name) {
}
