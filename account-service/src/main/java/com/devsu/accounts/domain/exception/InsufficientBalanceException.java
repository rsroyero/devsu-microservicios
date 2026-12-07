package com.devsu.accounts.domain.exception;

/**
 * Raised when a transaction would leave an account with a negative balance.
 *
 * <p>The message is the exact text required by the business (F3), so it is kept
 * in Spanish on purpose and returned to the client as is.</p>
 */
public class InsufficientBalanceException extends DomainException {

    public static final String MESSAGE = "Saldo no disponible";

    public InsufficientBalanceException() {
        super(MESSAGE);
    }
}
