package com.devsu.accounts.application.service;

import com.devsu.accounts.application.dto.AccountCommand;
import com.devsu.accounts.application.port.AccountRepository;
import com.devsu.accounts.application.port.CustomerRepository;
import com.devsu.accounts.domain.exception.AccountNotFoundException;
import com.devsu.accounts.domain.exception.CustomerNotFoundException;
import com.devsu.accounts.domain.exception.DuplicateAccountNumberException;
import com.devsu.accounts.domain.model.Account;

import java.util.List;

/**
 * Account use cases (F1: create, read, update). Framework-free: it only depends on the domain
 * and on its ports, and is registered as a bean by the infrastructure layer.
 */
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public AccountService(AccountRepository accountRepository, CustomerRepository customerRepository) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    /**
     * Opens an account for a customer known through customer-service's events.
     * It is active unless {@code active} is {@code false}.
     */
    public Account create(AccountCommand command) {
        if (customerRepository.findByCustomerId(command.customerId()).isEmpty()) {
            throw new CustomerNotFoundException(command.customerId());
        }
        if (accountRepository.existsByAccountNumber(command.accountNumber())) {
            throw new DuplicateAccountNumberException(command.accountNumber());
        }

        Account account = Account.open(
                command.accountNumber(),
                command.type(),
                command.initialBalance(),
                command.active() == null || command.active(),
                command.customerId());
        return accountRepository.save(account);
    }

    public List<Account> findAll() {
        return accountRepository.findAll();
    }

    /**
     * Changes the type and, when given, the status of the account.
     */
    public Account update(String accountNumber, AccountCommand command) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));

        account.changeType(command.type());
        if (Boolean.TRUE.equals(command.active())) {
            account.activate();
        } else if (Boolean.FALSE.equals(command.active())) {
            account.deactivate();
        }
        return accountRepository.save(account);
    }
}
