package com.devsu.accounts.domain.exception;

public class NotLatestTransactionException extends DomainException {

    public NotLatestTransactionException(Long id) {
        super("Transaction " + id + " is not the latest of its account; only the latest can be updated");
    }
}
