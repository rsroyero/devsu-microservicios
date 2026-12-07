package com.devsu.customers.infrastructure.persistence;

import com.devsu.customers.domain.model.Customer;

/**
 * Translates between the domain model and its JPA representation.
 */
final class CustomerEntityMapper {

    private CustomerEntityMapper() {
    }

    static CustomerEntity toEntity(Customer customer) {
        CustomerEntity entity = new CustomerEntity();
        entity.setId(customer.getId());
        entity.setCustomerId(customer.getCustomerId());
        entity.setName(customer.getName());
        entity.setGender(customer.getGender());
        entity.setAge(customer.getAge());
        entity.setIdentification(customer.getIdentification());
        entity.setAddress(customer.getAddress());
        entity.setPhone(customer.getPhone());
        entity.setPassword(customer.getPassword());
        entity.setActive(customer.isActive());
        return entity;
    }

    static Customer toDomain(CustomerEntity entity) {
        return Customer.restore(
                entity.getId(),
                entity.getCustomerId(),
                entity.getName(),
                entity.getGender(),
                entity.getAge(),
                entity.getIdentification(),
                entity.getAddress(),
                entity.getPhone(),
                entity.getPassword(),
                entity.isActive());
    }
}
