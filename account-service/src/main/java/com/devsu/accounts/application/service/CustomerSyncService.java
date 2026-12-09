package com.devsu.accounts.application.service;

import com.devsu.accounts.application.port.CustomerRepository;
import com.devsu.accounts.domain.model.Customer;

public class CustomerSyncService {

    private final CustomerRepository customerRepository;

    public CustomerSyncService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public void save(Customer customer) {
        customerRepository.save(customer);
    }

    public void delete(String customerId) {
        customerRepository.deleteByCustomerId(customerId);
    }
}
