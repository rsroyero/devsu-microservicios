package com.devsu.customers.application.service;

import com.devsu.customers.application.dto.CustomerCommand;
import com.devsu.customers.application.port.CustomerEventPublisher;
import com.devsu.customers.application.port.CustomerRepository;
import com.devsu.customers.application.port.PasswordHasher;
import com.devsu.customers.domain.event.CustomerEvent;
import com.devsu.customers.domain.exception.CustomerNotFoundException;
import com.devsu.customers.domain.exception.DomainValidationException;
import com.devsu.customers.domain.model.Customer;

import java.util.List;

/**
 * Customer use cases. Framework-free: it only depends on the domain and on its ports,
 * and is registered as a bean by the infrastructure layer.
 *
 * <p>Every change is saved first and then published as an event for account-service.</p>
 */
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final PasswordHasher passwordHasher;
    private final CustomerEventPublisher eventPublisher;

    public CustomerService(CustomerRepository customerRepository, PasswordHasher passwordHasher,
                           CustomerEventPublisher eventPublisher) {
        this.customerRepository = customerRepository;
        this.passwordHasher = passwordHasher;
        this.eventPublisher = eventPublisher;
    }

    public Customer create(CustomerCommand command) {
        Customer customer = Customer.create(
                command.name(),
                command.gender(),
                command.age(),
                command.identification(),
                command.address(),
                command.phone(),
                hashPassword(command.password()),
                command.active() == null || command.active());

        Customer saved = customerRepository.save(customer);
        eventPublisher.publish(CustomerEvent.created(saved));
        return saved;
    }

    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    /**
     * Full update: personal data is replaced. The password and status are only changed when provided.
     */
    public Customer update(String customerId, CustomerCommand command) {
        Customer customer = findExisting(customerId);
        applyChanges(customer, command);
        Customer saved = customerRepository.save(customer);
        eventPublisher.publish(CustomerEvent.updated(saved));
        return saved;
    }

    public void delete(String customerId) {
        Customer customer = findExisting(customerId);
        customerRepository.delete(customer);
        eventPublisher.publish(CustomerEvent.deleted(customer));
    }

    private Customer findExisting(String customerId) {
        return customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
    }

    private void applyChanges(Customer customer, CustomerCommand command) {
        customer.updateDetails(
                command.name(),
                command.gender(),
                command.age(),
                command.identification(),
                command.address(),
                command.phone());

        if (command.password() != null) {
            customer.changePassword(hashPassword(command.password()));
        }

        if (Boolean.TRUE.equals(command.active())) {
            customer.activate();
        } else if (Boolean.FALSE.equals(command.active())) {
            customer.deactivate();
        }
    }

    /**
     * The raw password is validated here because, once hashed, a blank value would look valid.
     */
    private String hashPassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new DomainValidationException("password is required");
        }
        return passwordHasher.hash(rawPassword);
    }
}
