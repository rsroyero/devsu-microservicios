package com.devsu.accounts.domain.exception;

public class DuplicateAccountNumberException extends DomainException {

    public DuplicateAccountNumberException(String accountNumber) {
        super("Account " + accountNumber + " already exists");
    }
}
