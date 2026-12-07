package com.devsu.accounts.application.service;

import com.devsu.accounts.application.port.CustomerRepository;
import com.devsu.accounts.domain.model.Customer;

/**
 * Keeps the local copy of customers in step with the events of customer-service
 * (asynchronous communication between the two services).
 */
public class CustomerSyncService {

    private final CustomerRepository customerRepository;

    public CustomerSyncService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    /**
     * Stores the customer, replacing the copy with the same {@code customerId} if there is one.
     */
    public void save(Customer customer) {
        customerRepository.save(customer);
    }

    public void delete(String customerId) {
        customerRepository.deleteByCustomerId(customerId);
    }
}
