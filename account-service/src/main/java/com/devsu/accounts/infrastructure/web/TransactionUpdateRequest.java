package com.devsu.accounts.infrastructure.web;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Body for PUT /api/movimientos/{id}: the new signed amount.
 */
public record TransactionUpdateRequest(@NotNull BigDecimal amount) {
}
