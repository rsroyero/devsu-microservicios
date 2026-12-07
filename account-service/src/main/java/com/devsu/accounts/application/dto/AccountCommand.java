package com.devsu.accounts.application.dto;

import com.devsu.accounts.domain.model.AccountType;

import java.math.BigDecimal;

/**
 * Input data for the account use cases.
 *
 * <p>On update only {@code type} and {@code active} are applied: the account number is the key,
 * the customer is the owner, and the initial balance is the base of every transaction.</p>
 */
public record AccountCommand(
        String accountNumber,
        AccountType type,
        BigDecimal initialBalance,
        Boolean active,
        String customerId) {
}
