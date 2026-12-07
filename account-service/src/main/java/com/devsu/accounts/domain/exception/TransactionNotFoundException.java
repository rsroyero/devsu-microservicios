package com.devsu.accounts.domain.exception;

public class TransactionNotFoundException extends DomainException {

    public TransactionNotFoundException(Long id) {
        super("Transaction not found: " + id);
    }
}
