package com.devsu.accounts.application.service;

import com.devsu.accounts.application.port.AccountRepository;
import com.devsu.accounts.application.port.TransactionRepository;
import com.devsu.accounts.domain.exception.AccountNotFoundException;
import com.devsu.accounts.domain.exception.NotLatestTransactionException;
import com.devsu.accounts.domain.exception.TransactionNotFoundException;
import com.devsu.accounts.domain.model.Account;
import com.devsu.accounts.domain.model.Transaction;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Transaction use cases (F1: create, read, update; F2; F3).
 *
 * <p>Each change updates the account balance and stores the transaction: both writes run in
 * one transaction, so the balance and the transaction history never disagree.
 * {@link Transactional} is the Jakarta standard annotation, not a Spring one.</p>
 */
@Transactional
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public TransactionService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    /**
     * Registers a signed amount on the account (positive deposit, negative withdrawal).
     */
    public Transaction create(String accountNumber, BigDecimal amount) {
        Account account = findAccount(accountNumber);
        Transaction transaction = account.register(amount, LocalDateTime.now());
        accountRepository.save(account);
        return transactionRepository.save(transaction);
    }

    public List<Transaction> findAll() {
        return transactionRepository.findAll();
    }

    /**
     * Changes the amount of a transaction. Only the latest transaction of its account can be
     * changed, because every transaction stores the balance left after it.
     */
    public Transaction update(Long id, BigDecimal amount) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(id));
        Transaction latest = transactionRepository.findLatestByAccountNumber(transaction.getAccountNumber())
                .orElseThrow(() -> new TransactionNotFoundException(id));
        if (!latest.getId().equals(id)) {
            throw new NotLatestTransactionException(id);
        }

        Account account = findAccount(transaction.getAccountNumber());
        Transaction amended = account.amend(transaction, amount);
        accountRepository.save(account);
        return transactionRepository.save(amended);
    }

    private Account findAccount(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }
}
