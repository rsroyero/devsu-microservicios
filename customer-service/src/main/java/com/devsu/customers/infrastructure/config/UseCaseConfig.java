package com.devsu.customers.infrastructure.config;

import com.devsu.customers.application.port.CustomerEventPublisher;
import com.devsu.customers.application.port.CustomerRepository;
import com.devsu.customers.application.port.PasswordHasher;
import com.devsu.customers.application.service.CustomerService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers the application use cases as Spring beans, so the application layer
 * stays free of framework annotations.
 */
@Configuration
public class UseCaseConfig {

    @Bean
    public CustomerService customerService(CustomerRepository customerRepository,
                                           PasswordHasher passwordHasher,
                                           CustomerEventPublisher eventPublisher) {
        return new CustomerService(customerRepository, passwordHasher, eventPublisher);
    }
}
