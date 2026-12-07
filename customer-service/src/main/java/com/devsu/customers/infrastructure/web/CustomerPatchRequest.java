package com.devsu.customers.infrastructure.web;

import com.devsu.customers.domain.model.Gender;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Body for PATCH (partial update): every field is optional, omitted fields keep their value.
 */
public record CustomerPatchRequest(
        @Pattern(regexp = ".*\\S.*", message = "must not be blank") @Size(max = 100) String name,
        Gender gender,
        @PositiveOrZero @Max(150) Integer age,
        @Pattern(regexp = ".*\\S.*", message = "must not be blank") @Size(max = 20) String identification,
        @Size(max = 150) String address,
        @Size(max = 20) String phone,
        @Size(min = 4, max = 72) String password,
        Boolean active) {
}
