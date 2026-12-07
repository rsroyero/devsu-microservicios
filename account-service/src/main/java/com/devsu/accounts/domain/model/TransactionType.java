package com.devsu.accounts.domain.model;

import java.math.BigDecimal;

public enum TransactionType {
    DEPOSIT,
    WITHDRAWAL;

    /**
     * The type follows the sign of the amount: positive is a deposit, negative a withdrawal.
     * Callers must reject a zero amount first.
     */
    static TransactionType of(BigDecimal amount) {
        return amount.signum() > 0 ? DEPOSIT : WITHDRAWAL;
    }
}
