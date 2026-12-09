package com.devsu.accounts.application.port;

import com.devsu.accounts.domain.model.Transaction;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository {

    Transaction save(Transaction transaction);

    Optional<Transaction> findById(Long id);

    List<Transaction> findAll();

    Optional<Transaction> findLatestByAccountNumber(String accountNumber);

    List<Transaction> findByCustomerIdAndDateBetween(String customerId, LocalDateTime from, LocalDateTime to);
}
