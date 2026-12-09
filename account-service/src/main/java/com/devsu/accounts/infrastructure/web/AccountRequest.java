package com.devsu.accounts.infrastructure.web;

import com.devsu.accounts.domain.model.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AccountRequest(
        @NotBlank @Size(max = 20) String accountNumber,
        @NotNull AccountType type,
        @NotNull BigDecimal initialBalance,
        Boolean active,
        @NotBlank String customerId) {
}
