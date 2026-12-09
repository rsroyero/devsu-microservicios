package com.devsu.accounts.application.service;

import com.devsu.accounts.application.dto.AccountCommand;
import com.devsu.accounts.application.port.AccountRepository;
import com.devsu.accounts.application.port.CustomerRepository;
import com.devsu.accounts.domain.exception.AccountNotFoundException;
import com.devsu.accounts.domain.exception.CustomerNotFoundException;
import com.devsu.accounts.domain.exception.DuplicateAccountNumberException;
import com.devsu.accounts.domain.model.Account;
import com.devsu.accounts.domain.model.AccountType;

import java.util.List;

public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public AccountService(AccountRepository accountRepository, CustomerRepository customerRepository) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    public Account create(AccountCommand command) {
        if (customerRepository.findByCustomerId(command.customerId()).isEmpty()) {
            throw new CustomerNotFoundException(command.customerId());
        }
        if (accountRepository.findByAccountNumber(command.accountNumber()).isPresent()) {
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

    public Account update(String accountNumber, AccountType type, Boolean active) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));

        account.changeType(type);
        if (active != null) {
            account.setActive(active);
        }
        return accountRepository.save(account);
    }
}
