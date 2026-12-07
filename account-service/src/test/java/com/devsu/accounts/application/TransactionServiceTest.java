package com.devsu.accounts.application;

import com.devsu.accounts.application.port.AccountRepository;
import com.devsu.accounts.application.port.TransactionRepository;
import com.devsu.accounts.application.service.TransactionService;
import com.devsu.accounts.domain.exception.AccountNotFoundException;
import com.devsu.accounts.domain.exception.InsufficientBalanceException;
import com.devsu.accounts.domain.exception.NotLatestTransactionException;
import com.devsu.accounts.domain.model.Account;
import com.devsu.accounts.domain.model.AccountType;
import com.devsu.accounts.domain.model.Transaction;
import com.devsu.accounts.domain.model.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    private static final String CUSTOMER_ID = "c0ffee00-0000-0000-0000-000000000001";
    private static final LocalDateTime DATE = LocalDateTime.of(2022, 2, 10, 9, 30);

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        lenient().when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private static Account account(String balance) {
        return Account.restore(1L, "478758", AccountType.SAVINGS, new BigDecimal("2000"),
                new BigDecimal(balance), true, CUSTOMER_ID, 0L);
    }

    @Test
    @DisplayName("create updates the account balance and stores the transaction")
    void createUpdatesBalanceAndStoresTransaction() {
        Account account = account("2000");
        when(accountRepository.findByAccountNumber("478758")).thenReturn(Optional.of(account));

        Transaction created = transactionService.create("478758", new BigDecimal("-575"));

        assertThat(created.getType()).isEqualTo(TransactionType.WITHDRAWAL);
        assertThat(created.getBalance()).isEqualByComparingTo("1425");
        assertThat(created.getDate()).isNotNull();
        verify(accountRepository).save(account);
        assertThat(account.getBalance()).isEqualByComparingTo("1425");
        verify(transactionRepository).save(created);
    }

    @Test
    @DisplayName("create without enough balance fails with 'Saldo no disponible' and saves nothing")
    void createWithoutBalanceSavesNothing() {
        when(accountRepository.findByAccountNumber("478758")).thenReturn(Optional.of(account("0")));

        assertThatThrownBy(() -> transactionService.create("478758", new BigDecimal("-1")))
                .isInstanceOf(InsufficientBalanceException.class)
                .hasMessage("Saldo no disponible");
        verify(accountRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    @DisplayName("create fails when the account does not exist")
    void createFailsWhenAccountMissing() {
        when(accountRepository.findByAccountNumber("478758")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.create("478758", BigDecimal.TEN))
                .isInstanceOf(AccountNotFoundException.class);
    }

    @Test
    @DisplayName("update replaces the amount of the latest transaction and recalculates the balance")
    void updateReplacesLatestAmount() {
        Transaction latest = Transaction.restore(5L, "478758", DATE, new BigDecimal("100"), new BigDecimal("1525"));
        Account account = account("1525");
        when(transactionRepository.findById(5L)).thenReturn(Optional.of(latest));
        when(transactionRepository.findLatestByAccountNumber("478758")).thenReturn(Optional.of(latest));
        when(accountRepository.findByAccountNumber("478758")).thenReturn(Optional.of(account));

        Transaction updated = transactionService.update(5L, new BigDecimal("-200"));

        assertThat(updated.getId()).isEqualTo(5L);
        assertThat(updated.getDate()).isEqualTo(DATE);
        assertThat(updated.getType()).isEqualTo(TransactionType.WITHDRAWAL);
        assertThat(updated.getAmount()).isEqualByComparingTo("-200");
        assertThat(updated.getBalance()).isEqualByComparingTo("1225");
        assertThat(account.getBalance()).isEqualByComparingTo("1225");
        verify(accountRepository).save(account);
    }

    @Test
    @DisplayName("update rejects a transaction that is not the latest of its account")
    void updateRejectsOlderTransaction() {
        Transaction older = Transaction.restore(4L, "478758", DATE, new BigDecimal("-575"), new BigDecimal("1425"));
        Transaction latest = Transaction.restore(5L, "478758", DATE, new BigDecimal("100"), new BigDecimal("1525"));
        when(transactionRepository.findById(4L)).thenReturn(Optional.of(older));
        when(transactionRepository.findLatestByAccountNumber("478758")).thenReturn(Optional.of(latest));

        assertThatThrownBy(() -> transactionService.update(4L, new BigDecimal("-600")))
                .isInstanceOf(NotLatestTransactionException.class);
        verify(accountRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }
}
