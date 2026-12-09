package com.devsu.customers.domain.model;

import com.devsu.customers.domain.exception.DomainValidationException;

public abstract class Person {

    private final Long id;
    private String name;
    private Gender gender;
    private Integer age;
    private String identification;
    private String address;
    private String phone;

    protected Person(Long id, String name, Gender gender, Integer age,
                     String identification, String address, String phone) {
        this.id = id;
        updateDetails(name, gender, age, identification, address, phone);
    }

    public final void updateDetails(String name, Gender gender, Integer age,
                                    String identification, String address, String phone) {
        this.name = requireText(name, "name");
        this.identification = requireText(identification, "identification");
        this.age = requireValidAge(age);
        this.gender = gender;
        this.address = address;
        this.phone = phone;
    }

    protected static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException(field + " is required");
        }
        return value.trim();
    }

    private static Integer requireValidAge(Integer age) {
        if (age != null && age < 0) {
            throw new DomainValidationException("age must not be negative");
        }
        return age;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Gender getGender() {
        return gender;
    }

    public Integer getAge() {
        return age;
    }

    public String getIdentification() {
        return identification;
    }

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }
}
