package com.devsu.accounts.application.dto;

import com.devsu.accounts.domain.model.AccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * One row of the account statement (F4): a transaction with its account and customer data.
 *
 * @param amount  the signed amount of the transaction
 * @param balance the available balance right after the transaction
 */
public record StatementLine(
        LocalDateTime date,
        String customerName,
        String accountNumber,
        AccountType accountType,
        BigDecimal initialBalance,
        boolean active,
        BigDecimal amount,
        BigDecimal balance) {
}
