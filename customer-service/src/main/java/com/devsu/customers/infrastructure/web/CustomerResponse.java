package com.devsu.customers.infrastructure.web;

import com.devsu.customers.domain.model.Gender;

/**
 * Customer representation returned by the API. The password is never exposed.
 */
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
