package com.devsu.accounts.infrastructure.persistence;

import com.devsu.accounts.application.port.CustomerRepository;
import com.devsu.accounts.domain.model.Customer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CustomerRepositoryAdapter implements CustomerRepository {

    private final CustomerJpaRepository jpaRepository;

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
