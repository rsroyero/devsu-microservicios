package com.devsu.accounts.infrastructure.web;

import com.devsu.accounts.domain.model.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Body for POST /api/cuentas. {@code active} defaults to {@code true}.
 */
public record AccountRequest(
        @NotBlank @Size(max = 20) String accountNumber,
        @NotNull AccountType type,
        @NotNull BigDecimal initialBalance,
        Boolean active,
        @NotBlank String customerId) {
}
