package com.devsu.accounts.infrastructure.web;

import com.devsu.accounts.domain.model.AccountType;
import jakarta.validation.constraints.NotNull;

public record AccountUpdateRequest(
        @NotNull AccountType type,
        Boolean active) {
}
