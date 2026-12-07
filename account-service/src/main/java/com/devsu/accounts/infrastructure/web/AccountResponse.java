package com.devsu.accounts.infrastructure.web;

import com.devsu.accounts.domain.model.AccountType;

import java.math.BigDecimal;

public record AccountResponse(
        String accountNumber,
        AccountType type,
        BigDecimal initialBalance,
        BigDecimal balance,
        boolean active,
        String customerId) {
}
