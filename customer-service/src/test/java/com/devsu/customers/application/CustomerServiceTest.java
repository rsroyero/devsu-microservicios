package com.devsu.customers.application;

import com.devsu.customers.application.dto.CustomerCommand;
import com.devsu.customers.application.port.CustomerEventPublisher;
import com.devsu.customers.application.port.CustomerRepository;
import com.devsu.customers.application.port.PasswordHasher;
import com.devsu.customers.application.service.CustomerService;
import com.devsu.customers.domain.event.CustomerEvent;
import com.devsu.customers.domain.event.CustomerEventType;
import com.devsu.customers.domain.exception.CustomerNotFoundException;
import com.devsu.customers.domain.exception.DomainValidationException;
import com.devsu.customers.domain.exception.DuplicateIdentificationException;
import com.devsu.customers.domain.model.Customer;
import com.devsu.customers.domain.model.Gender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    private static final String CUSTOMER_ID = "c0ffee00-0000-0000-0000-000000000001";

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private PasswordHasher passwordHasher;

    @Mock
    private CustomerEventPublisher eventPublisher;

    @InjectMocks
    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        lenient().when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(passwordHasher.hash(anyString())).thenAnswer(inv -> "hashed:" + inv.getArgument(0));
    }

    private static Customer existingCustomer() {
        return Customer.restore(1L, CUSTOMER_ID, "Jose Lema", Gender.MALE, 35, "1234567890",
                "Otavalo sn y principal", "098254785", "hashed:1234", true);
    }

    private CustomerEvent publishedEvent() {
        ArgumentCaptor<CustomerEvent> captor = ArgumentCaptor.forClass(CustomerEvent.class);
        verify(eventPublisher).publish(captor.capture());
        return captor.getValue();
    }

    private static CustomerCommand fullCommand(String identification, String password, Boolean active) {
        return new CustomerCommand("Jose Lema", Gender.MALE, 35, identification,
                "Otavalo sn y principal", "098254785", password, active);
    }

    @Test
    @DisplayName("create hashes the password and saves an active customer by default")
    void createHashesPasswordAndSaves() {
        Customer created = customerService.create(fullCommand("1234567890", "1234", null));

        assertThat(created.getPassword()).isEqualTo("hashed:1234");
        assertThat(created.isActive()).isTrue();
        assertThat(created.getCustomerId()).isNotBlank();
        verify(customerRepository).save(created);
    }

    @Test
    @DisplayName("create publishes a CUSTOMER_CREATED event with the saved customer")
    void createPublishesCreatedEvent() {
        Customer created = customerService.create(fullCommand("1234567890", "1234", null));

        CustomerEvent event = publishedEvent();
        assertThat(event.type()).isEqualTo(CustomerEventType.CUSTOMER_CREATED);
        assertThat(event.customerId()).isEqualTo(created.getCustomerId());
        assertThat(event.name()).isEqualTo("Jose Lema");
        assertThat(event.active()).isTrue();
    }

    @Test
    @DisplayName("create rejects an identification that already exists")
    void createRejectsDuplicateIdentification() {
        when(customerRepository.existsByIdentification("1234567890")).thenReturn(true);

        assertThatThrownBy(() -> customerService.create(fullCommand("1234567890", "1234", true)))
                .isInstanceOf(DuplicateIdentificationException.class);
        verify(customerRepository, never()).save(any());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    @DisplayName("create rejects a blank password before hashing it")
    void createRejectsBlankPassword() {
        assertThatThrownBy(() -> customerService.create(fullCommand("1234567890", "  ", true)))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("password is required");
        verify(passwordHasher, never()).hash(anyString());
    }

    @Test
    @DisplayName("findByCustomerId fails when the customer does not exist")
    void findByCustomerIdFailsWhenMissing() {
        when(customerRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.findByCustomerId(CUSTOMER_ID))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessageContaining(CUSTOMER_ID);
    }

    @Test
    @DisplayName("update replaces personal data and keeps the password when none is given")
    void updateKeepsPasswordWhenNotProvided() {
        when(customerRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.of(existingCustomer()));
        CustomerCommand command = new CustomerCommand("Jose A. Lema", Gender.MALE, 36, "1234567890",
                "Nueva direccion", "099999999", null, false);

        Customer updated = customerService.update(CUSTOMER_ID, command);

        assertThat(updated.getName()).isEqualTo("Jose A. Lema");
        assertThat(updated.getAddress()).isEqualTo("Nueva direccion");
        assertThat(updated.getPassword()).isEqualTo("hashed:1234");
        assertThat(updated.isActive()).isFalse();
        verify(customerRepository, never()).existsByIdentification(anyString());

        CustomerEvent event = publishedEvent();
        assertThat(event.type()).isEqualTo(CustomerEventType.CUSTOMER_UPDATED);
        assertThat(event.name()).isEqualTo("Jose A. Lema");
        assertThat(event.active()).isFalse();
    }

    @Test
    @DisplayName("update rejects changing the identification to one already in use")
    void updateRejectsIdentificationInUse() {
        when(customerRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.of(existingCustomer()));
        when(customerRepository.existsByIdentification("9999999999")).thenReturn(true);

        assertThatThrownBy(() -> customerService.update(CUSTOMER_ID, fullCommand("9999999999", null, true)))
                .isInstanceOf(DuplicateIdentificationException.class);
        verify(customerRepository, never()).save(any());
    }

    @Test
    @DisplayName("patch only changes the fields that are provided")
    void patchChangesOnlyProvidedFields() {
        when(customerRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.of(existingCustomer()));
        CustomerCommand command = new CustomerCommand(null, null, null, null,
                null, "091111111", "5678", null);

        Customer patched = customerService.patch(CUSTOMER_ID, command);

        assertThat(patched.getPhone()).isEqualTo("091111111");
        assertThat(patched.getPassword()).isEqualTo("hashed:5678");
        assertThat(patched.getName()).isEqualTo("Jose Lema");
        assertThat(patched.getAddress()).isEqualTo("Otavalo sn y principal");
        assertThat(patched.isActive()).isTrue();
        assertThat(publishedEvent().type()).isEqualTo(CustomerEventType.CUSTOMER_UPDATED);
    }

    @Test
    @DisplayName("delete removes an existing customer")
    void deleteRemovesExistingCustomer() {
        Customer customer = existingCustomer();
        when(customerRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.of(customer));

        customerService.delete(CUSTOMER_ID);

        verify(customerRepository).delete(customer);

        CustomerEvent event = publishedEvent();
        assertThat(event.type()).isEqualTo(CustomerEventType.CUSTOMER_DELETED);
        assertThat(event.customerId()).isEqualTo(CUSTOMER_ID);
    }
}
