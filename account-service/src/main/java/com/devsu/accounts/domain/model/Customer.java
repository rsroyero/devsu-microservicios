package com.devsu.accounts.domain.model;

/**
 * Local copy of a customer owned by customer-service, kept up to date from its events.
 *
 * <p>It holds only what this service needs: the {@code customerId} accounts are linked to,
 * and the name shown in the account statement.</p>
 */
public record Customer(String customerId, String name) {
}
