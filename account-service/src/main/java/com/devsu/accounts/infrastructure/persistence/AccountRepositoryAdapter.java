package com.devsu.accounts.infrastructure.persistence;

import com.devsu.accounts.application.port.AccountRepository;
import com.devsu.accounts.domain.model.Account;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA implementation of the {@link AccountRepository} port.
 */
@Repository
@RequiredArgsConstructor
public class AccountRepositoryAdapter implements AccountRepository {

    private final AccountJpaRepository jpaRepository;

    /**
     * The entity carries the version the account was read with, so if another transaction
     * updated it in between, the update fails with an optimistic locking exception.
     */
    @Override
    public Account save(Account account) {
        AccountEntity saved = jpaRepository.saveAndFlush(PersistenceMapper.toEntity(account));
        return PersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<Account> findByAccountNumber(String accountNumber) {
        return jpaRepository.findByAccountNumber(accountNumber).map(PersistenceMapper::toDomain);
    }

    @Override
    public List<Account> findAll() {
        return jpaRepository.findAll().stream().map(PersistenceMapper::toDomain).toList();
    }

    @Override
    public List<Account> findByCustomerId(String customerId) {
        return jpaRepository.findByCustomerId(customerId).stream().map(PersistenceMapper::toDomain).toList();
    }

    @Override
    public boolean existsByAccountNumber(String accountNumber) {
        return jpaRepository.existsByAccountNumber(accountNumber);
    }
}
