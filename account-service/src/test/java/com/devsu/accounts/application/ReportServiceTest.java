package com.devsu.accounts.application;

import com.devsu.accounts.application.dto.StatementLine;
import com.devsu.accounts.application.port.AccountRepository;
import com.devsu.accounts.application.port.CustomerRepository;
import com.devsu.accounts.application.port.TransactionRepository;
import com.devsu.accounts.application.service.ReportService;
import com.devsu.accounts.domain.exception.CustomerNotFoundException;
import com.devsu.accounts.domain.exception.DomainValidationException;
import com.devsu.accounts.domain.model.Account;
import com.devsu.accounts.domain.model.AccountType;
import com.devsu.accounts.domain.model.Customer;
import com.devsu.accounts.domain.model.Transaction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    private static final String CUSTOMER_ID = "c0ffee00-0000-0000-0000-000000000002";
    private static final LocalDate FROM = LocalDate.of(2022, 2, 1);
    private static final LocalDate TO = LocalDate.of(2022, 2, 10);

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private ReportService reportService;

    @Test
    @DisplayName("builds one line per transaction with its account and customer data (enunciado, caso 5)")
    void buildsStatementLines() {
        when(customerRepository.findByCustomerId(CUSTOMER_ID))
                .thenReturn(Optional.of(new Customer(CUSTOMER_ID, "Marianela Montalvo")));
        when(accountRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(List.of(
                Account.restore(1L, "225487", AccountType.CHECKING, new BigDecimal("100"),
                        new BigDecimal("700"), true, CUSTOMER_ID, 1L),
                Account.restore(2L, "496825", AccountType.SAVINGS, new BigDecimal("540"),
                        new BigDecimal("0"), true, CUSTOMER_ID, 1L)));
        LocalDateTime feb8 = LocalDateTime.of(2022, 2, 8, 10, 0);
        LocalDateTime feb10 = LocalDateTime.of(2022, 2, 10, 10, 0);
        when(transactionRepository.findByCustomerIdAndDateBetween(CUSTOMER_ID, FROM.atStartOfDay(), TO.atTime(LocalTime.MAX)))
                .thenReturn(List.of(
                        Transaction.restore(2L, "496825", feb8, new BigDecimal("-540"), new BigDecimal("0")),
                        Transaction.restore(1L, "225487", feb10, new BigDecimal("600"), new BigDecimal("700"))));

        List<StatementLine> statement = reportService.accountStatement(CUSTOMER_ID, FROM, TO);

        assertThat(statement).containsExactly(
                new StatementLine(feb8, "Marianela Montalvo", "496825", AccountType.SAVINGS,
                        new BigDecimal("540"), true, new BigDecimal("-540"), new BigDecimal("0")),
                new StatementLine(feb10, "Marianela Montalvo", "225487", AccountType.CHECKING,
                        new BigDecimal("100"), true, new BigDecimal("600"), new BigDecimal("700")));
    }

    @Test
    @DisplayName("fails when the customer is unknown")
    void failsForUnknownCustomer() {
        when(customerRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reportService.accountStatement(CUSTOMER_ID, FROM, TO))
                .isInstanceOf(CustomerNotFoundException.class);
    }

    @Test
    @DisplayName("rejects a range whose start is after its end")
    void rejectsInvertedRange() {
        assertThatThrownBy(() -> reportService.accountStatement(CUSTOMER_ID, TO, FROM))
                .isInstanceOf(DomainValidationException.class);
    }
}
