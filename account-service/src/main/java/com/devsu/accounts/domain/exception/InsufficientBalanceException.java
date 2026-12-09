package com.devsu.accounts.domain.exception;

public class InsufficientBalanceException extends DomainException {

    public InsufficientBalanceException() {
        super("Saldo no disponible"); // exact text required by F3
    }
}
