package com.devsu.accounts.infrastructure.persistence;

import com.devsu.accounts.application.port.TransactionRepository;
import com.devsu.accounts.domain.model.Transaction;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * JPA implementation of the {@link TransactionRepository} port.
 */
@Repository
@RequiredArgsConstructor
public class TransactionRepositoryAdapter implements TransactionRepository {

    private final TransactionJpaRepository jpaRepository;
    private final AccountJpaRepository accountJpaRepository;

    @Override
    public Transaction save(Transaction transaction) {
        AccountEntity account = accountJpaRepository.findByAccountNumber(transaction.getAccountNumber())
                .orElseThrow(() -> new IllegalStateException(
                        "Account " + transaction.getAccountNumber() + " must exist before its transactions"));
        TransactionEntity saved = jpaRepository.save(PersistenceMapper.toEntity(transaction, account));
        return PersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<Transaction> findById(Long id) {
        return jpaRepository.findById(id).map(PersistenceMapper::toDomain);
    }

    @Override
    public List<Transaction> findAll() {
        return jpaRepository.findAll().stream().map(PersistenceMapper::toDomain).toList();
    }

    @Override
    public Optional<Transaction> findLatestByAccountNumber(String accountNumber) {
        return jpaRepository.findFirstByAccountAccountNumberOrderByIdDesc(accountNumber).map(PersistenceMapper::toDomain);
    }

    @Override
    public List<Transaction> findByCustomerIdAndDateBetween(String customerId, LocalDateTime from, LocalDateTime to) {
        return jpaRepository.findByAccountCustomerIdAndDateBetweenOrderByDateAsc(customerId, from, to).stream()
                .map(PersistenceMapper::toDomain)
                .toList();
    }
}
