package com.devsu.accounts.domain;

import com.devsu.accounts.domain.exception.DomainValidationException;
import com.devsu.accounts.domain.exception.InsufficientBalanceException;
import com.devsu.accounts.domain.model.Account;
import com.devsu.accounts.domain.model.AccountType;
import com.devsu.accounts.domain.model.Transaction;
import com.devsu.accounts.domain.model.TransactionType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountTest {

    private static final String CUSTOMER_ID = "c0ffee00-0000-0000-0000-000000000001";
    private static final LocalDateTime NOW = LocalDateTime.of(2022, 2, 10, 9, 30);

    private static Account openAccount(String initialBalance) {
        return Account.open("478758", AccountType.SAVINGS, new BigDecimal(initialBalance), true, CUSTOMER_ID);
    }

    @Test
    @DisplayName("open starts the balance at the initial balance")
    void openStartsBalanceAtInitialBalance() {
        Account account = openAccount("2000");

        assertThat(account.getId()).isNull();
        assertThat(account.getVersion()).isNull();
        assertThat(account.getInitialBalance()).isEqualByComparingTo("2000");
        assertThat(account.getBalance()).isEqualByComparingTo("2000");
        assertThat(account.getCustomerId()).isEqualTo(CUSTOMER_ID);
    }

    @Test
    @DisplayName("open requires a type and an owner")
    void openRequiresTypeAndCustomer() {
        assertThatThrownBy(() -> Account.open("478758", null, BigDecimal.TEN, true, CUSTOMER_ID))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("type is required");
        assertThatThrownBy(() -> Account.open("478758", AccountType.SAVINGS, BigDecimal.TEN, true, " "))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("customerId is required");
    }

    @Test
    @DisplayName("a positive amount is a deposit that increases the balance")
    void depositIncreasesBalance() {
        Account account = openAccount("100");

        Transaction transaction = account.register(new BigDecimal("600"), NOW);

        assertThat(account.getBalance()).isEqualByComparingTo("700");
        assertThat(transaction.getType()).isEqualTo(TransactionType.DEPOSIT);
        assertThat(transaction.getAmount()).isEqualByComparingTo("600");
        assertThat(transaction.getBalance()).isEqualByComparingTo("700");
        assertThat(transaction.getAccountNumber()).isEqualTo("478758");
        assertThat(transaction.getDate()).isEqualTo(NOW);
    }

    @Test
    @DisplayName("a negative amount is a withdrawal that decreases the balance")
    void withdrawalDecreasesBalance() {
        Account account = openAccount("2000");

        Transaction transaction = account.register(new BigDecimal("-575"), NOW);

        assertThat(account.getBalance()).isEqualByComparingTo("1425");
        assertThat(transaction.getType()).isEqualTo(TransactionType.WITHDRAWAL);
        assertThat(transaction.getAmount()).isEqualByComparingTo("-575");
        assertThat(transaction.getBalance()).isEqualByComparingTo("1425");
    }

    @Test
    @DisplayName("withdrawing the whole balance leaves it at zero")
    void withdrawingWholeBalanceLeavesZero() {
        Account account = openAccount("540");

        account.register(new BigDecimal("-540"), NOW);

        assertThat(account.getBalance()).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("a withdrawal above the balance fails with 'Saldo no disponible' and leaves the balance untouched")
    void withdrawalAboveBalanceFails() {
        Account account = openAccount("0");

        assertThatThrownBy(() -> account.register(new BigDecimal("-0.01"), NOW))
                .isInstanceOf(InsufficientBalanceException.class)
                .hasMessage("Saldo no disponible");
        assertThat(account.getBalance()).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("a zero or missing amount is rejected")
    void zeroOrMissingAmountIsRejected() {
        Account account = openAccount("100");

        assertThatThrownBy(() -> account.register(BigDecimal.ZERO, NOW))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("amount must not be zero");
        assertThatThrownBy(() -> account.register(null, NOW))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("amount is required");
    }

    @Test
    @DisplayName("amend reverts the latest amount and applies the new one, keeping id and date")
    void amendReplacesLatestAmount() {
        Account account = openAccount("2000");
        Transaction latest = account.register(new BigDecimal("100"), NOW);

        Transaction amended = account.amend(latest, new BigDecimal("-200"));

        assertThat(account.getBalance()).isEqualByComparingTo("1800");
        assertThat(amended.getId()).isEqualTo(latest.getId());
        assertThat(amended.getDate()).isEqualTo(NOW);
        assertThat(amended.getType()).isEqualTo(TransactionType.WITHDRAWAL);
        assertThat(amended.getAmount()).isEqualByComparingTo("-200");
        assertThat(amended.getBalance()).isEqualByComparingTo("1800");
    }

    @Test
    @DisplayName("amend fails with 'Saldo no disponible' if the new amount leaves a negative balance")
    void amendWithoutBalanceFails() {
        Account account = openAccount("100");
        Transaction latest = account.register(new BigDecimal("-50"), NOW);

        assertThatThrownBy(() -> account.amend(latest, new BigDecimal("-101")))
                .isInstanceOf(InsufficientBalanceException.class)
                .hasMessage("Saldo no disponible");
        assertThat(account.getBalance()).isEqualByComparingTo("50");
    }

    @Test
    @DisplayName("restore keeps the stored balance and version")
    void restoreKeepsStoredState() {
        Account account = Account.restore(7L, "225487", AccountType.CHECKING, new BigDecimal("100"),
                new BigDecimal("700"), true, CUSTOMER_ID, 3L);

        assertThat(account.getId()).isEqualTo(7L);
        assertThat(account.getBalance()).isEqualByComparingTo("700");
        assertThat(account.getVersion()).isEqualTo(3L);
    }
}
