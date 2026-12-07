package com.devsu.customers.domain;

import com.devsu.customers.domain.exception.DomainValidationException;
import com.devsu.customers.domain.model.Customer;
import com.devsu.customers.domain.model.Gender;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CustomerTest {

    private static Customer newCustomer() {
        return Customer.create("Jose Lema", Gender.MALE, 35, "1234567890",
                "Otavalo sn y principal", "098254785", "encoded-1234", true);
    }

    @Test
    @DisplayName("create assigns a customerId and keeps the given data")
    void createAssignsCustomerIdAndKeepsData() {
        Customer customer = newCustomer();

        assertThat(customer.getId()).isNull();
        assertThat(customer.getCustomerId()).isNotBlank();
        assertThat(customer.getName()).isEqualTo("Jose Lema");
        assertThat(customer.getIdentification()).isEqualTo("1234567890");
        assertThat(customer.getAddress()).isEqualTo("Otavalo sn y principal");
        assertThat(customer.getPhone()).isEqualTo("098254785");
        assertThat(customer.getPassword()).isEqualTo("encoded-1234");
        assertThat(customer.isActive()).isTrue();
    }

    @Test
    @DisplayName("each new customer gets a different customerId")
    void createAssignsUniqueCustomerIds() {
        assertThat(newCustomer().getCustomerId()).isNotEqualTo(newCustomer().getCustomerId());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    @DisplayName("create rejects a missing name")
    void createRejectsMissingName(String name) {
        assertThatThrownBy(() -> Customer.create(name, Gender.MALE, 35, "1234567890",
                "address", "phone", "encoded", true))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("name is required");
    }

    @Test
    @DisplayName("create rejects a negative age")
    void createRejectsNegativeAge() {
        assertThatThrownBy(() -> Customer.create("Jose Lema", Gender.MALE, -1, "1234567890",
                "address", "phone", "encoded", true))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("age must not be negative");
    }

    @Test
    @DisplayName("deactivate and activate toggle the customer status")
    void deactivateAndActivateToggleStatus() {
        Customer customer = newCustomer();

        customer.deactivate();
        assertThat(customer.isActive()).isFalse();

        customer.activate();
        assertThat(customer.isActive()).isTrue();
    }

    @Test
    @DisplayName("updateDetails changes personal data but keeps the customerId")
    void updateDetailsKeepsCustomerId() {
        Customer customer = newCustomer();
        String customerId = customer.getCustomerId();

        customer.updateDetails("Jose A. Lema", Gender.MALE, 36, "1234567890",
                "Nueva direccion", "099999999");

        assertThat(customer.getCustomerId()).isEqualTo(customerId);
        assertThat(customer.getName()).isEqualTo("Jose A. Lema");
        assertThat(customer.getAge()).isEqualTo(36);
        assertThat(customer.getAddress()).isEqualTo("Nueva direccion");
    }
}
