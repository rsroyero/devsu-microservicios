package com.devsu.accounts.infrastructure.web;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TransactionUpdateRequest(@NotNull BigDecimal amount) {
}
