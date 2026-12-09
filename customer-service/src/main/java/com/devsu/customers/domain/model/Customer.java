package com.devsu.customers.domain.model;

import java.util.UUID;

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

    public static Customer create(String name, Gender gender, Integer age, String identification,
                                  String address, String phone, String encodedPassword, boolean active) {
        return new Customer(null, UUID.randomUUID().toString(), name, gender, age,
                identification, address, phone, encodedPassword, active);
    }

    public static Customer restore(Long id, String customerId, String name, Gender gender, Integer age,
                                   String identification, String address, String phone,
                                   String encodedPassword, boolean active) {
        return new Customer(id, customerId, name, gender, age,
                identification, address, phone, encodedPassword, active);
    }

    public void changePassword(String encodedPassword) {
        this.password = requireText(encodedPassword, "password");
    }

    public void setActive(boolean active) {
        this.active = active;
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
