package com.devsu.customers.domain.model;

import java.util.UUID;

/**
 * A bank customer. Extends {@link Person} with the credentials and status
 * needed to operate accounts.
 *
 * <p>{@code customerId} is the public, immutable business key: it is the identifier
 * exposed by the API and shared with other microservices, so the database id never
 * leaks outside this service.</p>
 *
 * <p>{@code password} always holds an already-encoded value; encoding is an
 * application concern, not a domain one.</p>
 */
public class Customer extends Person {

    private final String customerId;
    private String password;
    private boolean active;

    private Customer(Long id, String customerId, String name, Gender gender, Integer age,
                     String identification, String address, String phone,
                     String password, boolean active) {
        super(id, name, gender, age, identification, address, phone);
        this.customerId = requireText(customerId, "customerId");
        this.password = requireText(password, "password");
        this.active = active;
    }

    /**
     * Creates a new customer, assigning it a fresh {@code customerId}.
     */
    public static Customer create(String name, Gender gender, Integer age, String identification,
                                  String address, String phone, String encodedPassword, boolean active) {
        return new Customer(null, UUID.randomUUID().toString(), name, gender, age,
                identification, address, phone, encodedPassword, active);
    }

    /**
     * Rebuilds an existing customer from its stored state (e.g. from the database).
     */
    public static Customer restore(Long id, String customerId, String name, Gender gender, Integer age,
                                   String identification, String address, String phone,
                                   String encodedPassword, boolean active) {
        return new Customer(id, customerId, name, gender, age,
                identification, address, phone, encodedPassword, active);
    }

    public void updateDetails(String name, Gender gender, Integer age, String identification,
                              String address, String phone) {
        updatePersonalData(name, gender, age, identification, address, phone);
    }

    public void changePassword(String encodedPassword) {
        this.password = requireText(encodedPassword, "password");
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getPassword() {
        return password;
    }

    public boolean isActive() {
        return active;
    }
}
