package com.devsu.accounts.infrastructure.persistence;

import com.devsu.accounts.application.port.CustomerRepository;
import com.devsu.accounts.domain.model.Customer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * JPA implementation of the {@link CustomerRepository} port.
 */
@Repository
@RequiredArgsConstructor
public class CustomerRepositoryAdapter implements CustomerRepository {

    private final CustomerJpaRepository jpaRepository;

    /**
     * The primary key is the {@code customerId}, so saving inserts a new copy
     * or replaces the existing one.
     */
    @Override
    public Customer save(Customer customer) {
        return PersistenceMapper.toDomain(jpaRepository.save(PersistenceMapper.toEntity(customer)));
    }

    @Override
    public Optional<Customer> findByCustomerId(String customerId) {
        return jpaRepository.findById(customerId).map(PersistenceMapper::toDomain);
    }

    @Override
    public void deleteByCustomerId(String customerId) {
        jpaRepository.deleteById(customerId);
    }
}
