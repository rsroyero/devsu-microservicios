package com.devsu.customers.infrastructure.web;

import com.devsu.customers.domain.model.Gender;

public record CustomerResponse(
        String customerId,
        String name,
        Gender gender,
        Integer age,
        String identification,
        String address,
        String phone,
        boolean active) {
}
