package com.devsu.customers.application.port;

import com.devsu.customers.domain.model.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository {

    Customer save(Customer customer);

    Optional<Customer> findByCustomerId(String customerId);

    List<Customer> findAll();

    void delete(Customer customer);
}
