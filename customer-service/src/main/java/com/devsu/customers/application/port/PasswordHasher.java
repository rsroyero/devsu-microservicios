package com.devsu.customers.application.port;

/**
 * Hashes raw passwords before they are stored. Implemented by the infrastructure layer.
 */
public interface PasswordHasher {

    String hash(String rawPassword);
}
