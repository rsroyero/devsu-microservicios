package com.devsu.accounts.application.port;

import com.devsu.accounts.domain.model.Customer;

import java.util.Optional;

public interface CustomerRepository {

    Customer save(Customer customer);

    Optional<Customer> findByCustomerId(String customerId);

    void deleteByCustomerId(String customerId);
}
