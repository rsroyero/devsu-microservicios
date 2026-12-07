package com.devsu.accounts.application.port;

import com.devsu.accounts.domain.model.Customer;

import java.util.Optional;

/**
 * Persistence port for the local copy of customers. Implemented by the infrastructure layer.
 */
public interface CustomerRepository {

    /**
     * Inserts the customer or replaces the stored copy with the same {@code customerId}.
     */
    Customer save(Customer customer);

    Optional<Customer> findByCustomerId(String customerId);

    void deleteByCustomerId(String customerId);
}
