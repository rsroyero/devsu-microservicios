package com.devsu.customers.domain.exception;

public class DuplicateIdentificationException extends DomainException {

    public DuplicateIdentificationException(String identification) {
        super("A person with identification " + identification + " already exists");
    }
}
