package com.devsu.accounts.application;

import com.devsu.accounts.application.dto.AccountCommand;
import com.devsu.accounts.application.port.AccountRepository;
import com.devsu.accounts.application.port.CustomerRepository;
import com.devsu.accounts.application.service.AccountService;
import com.devsu.accounts.domain.exception.AccountNotFoundException;
import com.devsu.accounts.domain.exception.CustomerNotFoundException;
import com.devsu.accounts.domain.exception.DuplicateAccountNumberException;
import com.devsu.accounts.domain.model.Account;
import com.devsu.accounts.domain.model.AccountType;
import com.devsu.accounts.domain.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    private static final String CUSTOMER_ID = "c0ffee00-0000-0000-0000-000000000001";

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private AccountService accountService;

    @BeforeEach
    void setUp() {
        lenient().when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private static AccountCommand command(Boolean active) {
        return new AccountCommand("478758", AccountType.SAVINGS, new BigDecimal("2000"), active, CUSTOMER_ID);
    }

    @Test
    @DisplayName("create opens an active account for a known customer")
    void createOpensAccountForKnownCustomer() {
        when(customerRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.of(new Customer(CUSTOMER_ID, "Jose Lema")));

        Account created = accountService.create(command(null));

        assertThat(created.getAccountNumber()).isEqualTo("478758");
        assertThat(created.getBalance()).isEqualByComparingTo("2000");
        assertThat(created.isActive()).isTrue();
        verify(accountRepository).save(created);
    }

    @Test
    @DisplayName("create rejects a customer this service does not know")
    void createRejectsUnknownCustomer() {
        when(customerRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.create(command(true)))
                .isInstanceOf(CustomerNotFoundException.class);
        verify(accountRepository, never()).save(any());
    }

    @Test
    @DisplayName("create rejects an account number that already exists")
    void createRejectsDuplicateAccountNumber() {
        when(customerRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.of(new Customer(CUSTOMER_ID, "Jose Lema")));
        when(accountRepository.existsByAccountNumber("478758")).thenReturn(true);

        assertThatThrownBy(() -> accountService.create(command(true)))
                .isInstanceOf(DuplicateAccountNumberException.class);
        verify(accountRepository, never()).save(any());
    }

    @Test
    @DisplayName("update changes only the type and the status")
    void updateChangesTypeAndStatus() {
        Account existing = Account.restore(1L, "478758", AccountType.SAVINGS, new BigDecimal("2000"),
                new BigDecimal("1425"), true, CUSTOMER_ID, 2L);
        when(accountRepository.findByAccountNumber("478758")).thenReturn(Optional.of(existing));
        AccountCommand command = new AccountCommand("999999", AccountType.CHECKING, new BigDecimal("1"),
                false, "other-customer");

        Account updated = accountService.update("478758", command);

        assertThat(updated.getType()).isEqualTo(AccountType.CHECKING);
        assertThat(updated.isActive()).isFalse();
        assertThat(updated.getAccountNumber()).isEqualTo("478758");
        assertThat(updated.getInitialBalance()).isEqualByComparingTo("2000");
        assertThat(updated.getBalance()).isEqualByComparingTo("1425");
        assertThat(updated.getCustomerId()).isEqualTo(CUSTOMER_ID);
    }

    @Test
    @DisplayName("update fails when the account does not exist")
    void updateFailsWhenMissing() {
        when(accountRepository.findByAccountNumber("478758")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.update("478758", command(true)))
                .isInstanceOf(AccountNotFoundException.class);
    }
}
