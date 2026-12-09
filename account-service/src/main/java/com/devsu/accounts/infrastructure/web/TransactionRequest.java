package com.devsu.accounts.infrastructure.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TransactionRequest(
        @NotBlank String accountNumber,
        @NotNull BigDecimal amount) {
}
