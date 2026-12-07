package com.devsu.accounts.infrastructure.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Body for POST /api/movimientos. {@code amount} is signed: positive for a deposit,
 * negative for a withdrawal.
 */
public record TransactionRequest(
        @NotBlank String accountNumber,
        @NotNull BigDecimal amount) {
}
