package com.devsu.customers.application.dto;

import com.devsu.customers.domain.model.Gender;

/**
 * Input data for the customer use cases.
 *
 * <p>For a partial update ({@code patch}) a {@code null} field means "keep the current value".
 * {@code password} is the raw password; it is hashed by the use case before being stored.</p>
 */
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
