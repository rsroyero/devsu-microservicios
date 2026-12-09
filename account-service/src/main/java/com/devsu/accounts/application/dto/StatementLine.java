package com.devsu.accounts.application.dto;

import com.devsu.accounts.domain.model.AccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
