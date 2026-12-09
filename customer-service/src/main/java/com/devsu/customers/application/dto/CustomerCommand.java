package com.devsu.customers.application.dto;

import com.devsu.customers.domain.model.Gender;

public record CustomerCommand(
        String name,
        Gender gender,
        Integer age,
        String identification,
        String address,
        String phone,
        String password,
        Boolean active) {
}
