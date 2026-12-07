package com.devsu.accounts.infrastructure.web;

import com.devsu.accounts.domain.model.AccountType;
import jakarta.validation.constraints.NotNull;

/**
 * Body for PUT /api/cuentas/{accountNumber}: only the type and the status can change.
 * {@code active} is optional; when omitted the status is kept.
 */
public record AccountUpdateRequest(
        @NotNull AccountType type,
        Boolean active) {
}
