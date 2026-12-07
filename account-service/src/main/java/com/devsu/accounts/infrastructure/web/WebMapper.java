package com.devsu.accounts.infrastructure.web;

import com.devsu.accounts.application.dto.AccountCommand;
import com.devsu.accounts.application.dto.StatementLine;
import com.devsu.accounts.domain.model.Account;
import com.devsu.accounts.domain.model.AccountType;
import com.devsu.accounts.domain.model.Transaction;

import java.time.format.DateTimeFormatter;

/**
 * Translates between the API contract and the application layer.
 */
final class WebMapper {

    /** Date format of the statement example: "10/2/2022". */
    private static final DateTimeFormatter STATEMENT_DATE = DateTimeFormatter.ofPattern("d/M/yyyy");

    private WebMapper() {
    }

    static AccountCommand toCommand(AccountRequest request) {
        return new AccountCommand(
                request.accountNumber(),
                request.type(),
                request.initialBalance(),
                request.active(),
                request.customerId());
    }

    static AccountCommand toCommand(AccountUpdateRequest request) {
        return new AccountCommand(null, request.type(), null, request.active(), null);
    }

    static AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getAccountNumber(),
                account.getType(),
                account.getInitialBalance(),
                account.getBalance(),
                account.isActive(),
                account.getCustomerId());
    }

    static TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getAccountNumber(),
                transaction.getDate(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getBalance());
    }

    static StatementLineResponse toResponse(StatementLine line) {
        return new StatementLineResponse(
                line.date().format(STATEMENT_DATE),
                line.customerName(),
                line.accountNumber(),
                accountTypeLabel(line.accountType()),
                line.initialBalance(),
                line.active(),
                line.amount(),
                line.balance());
    }

    private static String accountTypeLabel(AccountType type) {
        return switch (type) {
            case SAVINGS -> "Ahorros";
            case CHECKING -> "Corriente";
        };
    }
}
