package com.devsu.accounts.application.service;

import com.devsu.accounts.application.dto.StatementLine;
import com.devsu.accounts.application.port.AccountRepository;
import com.devsu.accounts.application.port.CustomerRepository;
import com.devsu.accounts.application.port.TransactionRepository;
import com.devsu.accounts.domain.exception.CustomerNotFoundException;
import com.devsu.accounts.domain.exception.DomainValidationException;
import com.devsu.accounts.domain.model.Account;
import com.devsu.accounts.domain.model.Customer;
import com.devsu.accounts.domain.model.Transaction;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Account statement ("estado de cuenta", F4): the customer's transactions in a date range,
 * one line each, with their account data and the balance left after each one.
 */
public class ReportService {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public ReportService(CustomerRepository customerRepository, AccountRepository accountRepository,
                         TransactionRepository transactionRepository) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    /**
     * @param from first day of the range (inclusive)
     * @param to   last day of the range (inclusive)
     */
    public List<StatementLine> accountStatement(String customerId, LocalDate from, LocalDate to) {
        if (from == null || to == null || from.isAfter(to)) {
            throw new DomainValidationException("the date range must have a start that is not after its end");
        }
        Customer customer = customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));

        Map<String, Account> accounts = accountRepository.findByCustomerId(customerId).stream()
                .collect(Collectors.toMap(Account::getAccountNumber, Function.identity()));

        return transactionRepository
                .findByCustomerIdAndDateBetween(customerId, from.atStartOfDay(), to.atTime(LocalTime.MAX))
                .stream()
                .map(transaction -> toLine(customer, accounts.get(transaction.getAccountNumber()), transaction))
                .toList();
    }

    private static StatementLine toLine(Customer customer, Account account, Transaction transaction) {
        return new StatementLine(
                transaction.getDate(),
                customer.name(),
                account.getAccountNumber(),
                account.getType(),
                account.getInitialBalance(),
                account.isActive(),
                transaction.getAmount(),
                transaction.getBalance());
    }
}
