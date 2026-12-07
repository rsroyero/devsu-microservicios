package com.devsu.accounts.application.port;

import com.devsu.accounts.domain.model.Transaction;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Persistence port for transactions. Implemented by the infrastructure layer.
 */
public interface TransactionRepository {

    Transaction save(Transaction transaction);

    Optional<Transaction> findById(Long id);

    List<Transaction> findAll();

    /**
     * The most recently registered transaction of the account, if it has any.
     */
    Optional<Transaction> findLatestByAccountNumber(String accountNumber);

    /**
     * Transactions of every account of the customer between both dates (inclusive),
     * oldest first. Used by the account statement.
     */
    List<Transaction> findByCustomerIdAndDateBetween(String customerId, LocalDateTime from, LocalDateTime to);
}
