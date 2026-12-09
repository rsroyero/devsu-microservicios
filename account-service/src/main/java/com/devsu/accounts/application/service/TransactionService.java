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

// Balance and transaction are saved together. Jakarta's annotation keeps this layer free of Spring.
@Transactional
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public TransactionService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public Transaction create(String accountNumber, BigDecimal amount) {
        Account account = findAccount(accountNumber);
        Transaction transaction = account.register(amount, LocalDateTime.now());
        accountRepository.save(account);
        return transactionRepository.save(transaction);
    }

    public List<Transaction> findAll() {
        return transactionRepository.findAll();
    }

    public Transaction update(Long id, BigDecimal amount) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(id));
        transactionRepository.findLatestByAccountNumber(transaction.getAccountNumber())
                .filter(latest -> latest.getId().equals(id))
                .orElseThrow(() -> new NotLatestTransactionException(id));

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
