package com.devsu.customers.infrastructure.persistence;

import com.devsu.customers.application.port.CustomerRepository;
import com.devsu.customers.domain.model.Customer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA implementation of the {@link CustomerRepository} port.
 */
@Repository
@RequiredArgsConstructor
public class CustomerRepositoryAdapter implements CustomerRepository {

    private final CustomerJpaRepository jpaRepository;

    @Override
    public Customer save(Customer customer) {
        CustomerEntity saved = jpaRepository.save(CustomerEntityMapper.toEntity(customer));
        return CustomerEntityMapper.toDomain(saved);
    }

    @Override
    public Optional<Customer> findByCustomerId(String customerId) {
        return jpaRepository.findByCustomerId(customerId).map(CustomerEntityMapper::toDomain);
    }

    @Override
    public List<Customer> findAll() {
        return jpaRepository.findAll().stream().map(CustomerEntityMapper::toDomain).toList();
    }

    @Override
    public boolean existsByIdentification(String identification) {
        return jpaRepository.existsByIdentification(identification);
    }

    @Override
    public void delete(Customer customer) {
        jpaRepository.deleteById(customer.getId());
    }
}
