package com.devsu.accounts.application.dto;

import com.devsu.accounts.domain.model.AccountType;

import java.math.BigDecimal;

public record AccountCommand(
        String accountNumber,
        AccountType type,
        BigDecimal initialBalance,
        Boolean active,
        String customerId) {
}
