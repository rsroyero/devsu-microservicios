package com.devsu.customers.infrastructure.web;

import com.devsu.customers.domain.model.Gender;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Body for POST (create) and PUT (full update).
 * {@code password} is required on create and optional on update (validated by the use case);
 * {@code active} defaults to {@code true} on create.
 */
public record CustomerRequest(
        @NotBlank @Size(max = 100) String name,
        Gender gender,
        @PositiveOrZero @Max(150) Integer age,
        @NotBlank @Size(max = 20) String identification,
        @Size(max = 150) String address,
        @Size(max = 20) String phone,
        @Size(min = 4, max = 72) String password,
        Boolean active) {
}
