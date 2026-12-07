package com.devsu.customers.domain.exception;

/**
 * Raised when a domain object would be left in an invalid state.
 */
public class DomainValidationException extends DomainException {

    public DomainValidationException(String message) {
        super(message);
    }
}
