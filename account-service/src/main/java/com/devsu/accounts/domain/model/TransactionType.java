package com.devsu.accounts.domain.model;

import java.math.BigDecimal;

public enum TransactionType {
    DEPOSIT,
    WITHDRAWAL;

    static TransactionType of(BigDecimal amount) {
        return amount.signum() > 0 ? DEPOSIT : WITHDRAWAL;
    }
}
