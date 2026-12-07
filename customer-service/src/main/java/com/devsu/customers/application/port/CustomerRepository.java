package com.devsu.customers.application.port;

import com.devsu.customers.domain.model.Customer;

import java.util.List;
import java.util.Optional;

/**
 * Persistence port for customers. Implemented by the infrastructure layer.
 */
public interface CustomerRepository {

    Customer save(Customer customer);

    Optional<Customer> findByCustomerId(String customerId);

    List<Customer> findAll();

    boolean existsByIdentification(String identification);

    void delete(Customer customer);
}
