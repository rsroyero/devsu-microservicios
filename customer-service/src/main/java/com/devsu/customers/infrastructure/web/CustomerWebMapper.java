package com.devsu.customers.infrastructure.web;

import com.devsu.customers.application.dto.CustomerCommand;
import com.devsu.customers.domain.model.Customer;

/**
 * Translates between the API contract and the application layer.
 */
final class CustomerWebMapper {

    private CustomerWebMapper() {
    }

    static CustomerCommand toCommand(CustomerRequest request) {
        return new CustomerCommand(
                request.name(),
                request.gender(),
                request.age(),
                request.identification(),
                request.address(),
                request.phone(),
                request.password(),
                request.active());
    }

    static CustomerCommand toCommand(CustomerPatchRequest request) {
        return new CustomerCommand(
                request.name(),
                request.gender(),
                request.age(),
                request.identification(),
                request.address(),
                request.phone(),
                request.password(),
                request.active());
    }

    static CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getCustomerId(),
                customer.getName(),
                customer.getGender(),
                customer.getAge(),
                customer.getIdentification(),
                customer.getAddress(),
                customer.getPhone(),
                customer.isActive());
    }
}
