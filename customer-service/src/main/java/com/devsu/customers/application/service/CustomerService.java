package com.devsu.customers.application.service;

import com.devsu.customers.application.dto.CustomerCommand;
import com.devsu.customers.application.port.CustomerEventPublisher;
import com.devsu.customers.application.port.CustomerRepository;
import com.devsu.customers.application.port.PasswordHasher;
import com.devsu.customers.domain.event.CustomerEvent;
import com.devsu.customers.domain.exception.CustomerNotFoundException;
import com.devsu.customers.domain.exception.DomainValidationException;
import com.devsu.customers.domain.exception.DuplicateIdentificationException;
import com.devsu.customers.domain.model.Customer;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * Customer use cases. Framework-free: it only depends on the domain and on its ports,
 * and is registered as a bean by the infrastructure layer.
 *
 * <p>Each use case runs in one transaction; its events are sent only after that transaction
 * commits. {@link Transactional} is the Jakarta standard annotation, not a Spring one:
 * Spring applies it, but this class does not depend on Spring.</p>
 */
@Transactional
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
        ensureIdentificationIsAvailable(command.identification());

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

    public Customer findByCustomerId(String customerId) {
        return customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
    }

    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    /**
     * Full update: personal data is replaced. The password and status are only changed when provided.
     */
    public Customer update(String customerId, CustomerCommand command) {
        Customer customer = findByCustomerId(customerId);
        applyChanges(customer, command);
        return saveUpdated(customer);
    }

    /**
     * Partial update: only the non-null fields of the command are changed.
     */
    public Customer patch(String customerId, CustomerCommand command) {
        Customer customer = findByCustomerId(customerId);
        applyChanges(customer, withCurrentValuesForMissingFields(command, customer));
        return saveUpdated(customer);
    }

    public void delete(String customerId) {
        Customer customer = findByCustomerId(customerId);
        customerRepository.delete(customer);
        eventPublisher.publish(CustomerEvent.deleted(customer));
    }

    private Customer saveUpdated(Customer customer) {
        Customer saved = customerRepository.save(customer);
        eventPublisher.publish(CustomerEvent.updated(saved));
        return saved;
    }

    private void applyChanges(Customer customer, CustomerCommand command) {
        if (!Objects.equals(customer.getIdentification(), command.identification())) {
            ensureIdentificationIsAvailable(command.identification());
        }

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

    private static CustomerCommand withCurrentValuesForMissingFields(CustomerCommand command, Customer current) {
        return new CustomerCommand(
                valueOrCurrent(command.name(), current.getName()),
                valueOrCurrent(command.gender(), current.getGender()),
                valueOrCurrent(command.age(), current.getAge()),
                valueOrCurrent(command.identification(), current.getIdentification()),
                valueOrCurrent(command.address(), current.getAddress()),
                valueOrCurrent(command.phone(), current.getPhone()),
                command.password(),
                command.active());
    }

    private static <T> T valueOrCurrent(T value, T current) {
        return value != null ? value : current;
    }

    private void ensureIdentificationIsAvailable(String identification) {
        if (identification != null && customerRepository.existsByIdentification(identification)) {
            throw new DuplicateIdentificationException(identification);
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
