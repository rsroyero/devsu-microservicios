package com.devsu.accounts.infrastructure.web;

import com.devsu.accounts.domain.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @param balance the available balance right after the transaction
 */
public record TransactionResponse(
        Long id,
        String accountNumber,
        LocalDateTime date,
        TransactionType type,
        BigDecimal amount,
        BigDecimal balance) {
}
