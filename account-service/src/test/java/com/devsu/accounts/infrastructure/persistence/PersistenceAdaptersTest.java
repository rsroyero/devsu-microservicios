package com.devsu.accounts.infrastructure.persistence;

import com.devsu.accounts.domain.model.Account;
import com.devsu.accounts.domain.model.AccountType;
import com.devsu.accounts.domain.model.Customer;
import com.devsu.accounts.domain.model.Transaction;
import com.devsu.accounts.domain.model.TransactionType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Runs the persistence adapters against the real PostgreSQL database. Each test runs in a
 * transaction that is rolled back at the end, so no data is left behind.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({AccountRepositoryAdapter.class, TransactionRepositoryAdapter.class, CustomerRepositoryAdapter.class})
class PersistenceAdaptersTest {

    private static final String CUSTOMER_ID = "it-customer-0000-0000-000000000001";
    private static final String OTHER_CUSTOMER_ID = "it-customer-0000-0000-000000000002";

    @Autowired
    private AccountRepositoryAdapter accountRepository;

    @Autowired
    private TransactionRepositoryAdapter transactionRepository;

    @Autowired
    private CustomerRepositoryAdapter customerRepository;

    private Account openAccount(String accountNumber, String initialBalance, String customerId) {
        return accountRepository.save(Account.open(accountNumber, AccountType.SAVINGS,
                new BigDecimal(initialBalance), true, customerId));
    }

    @Test
    @DisplayName("saves an account and reads it back by its account number")
    void savesAndFindsAccount() {
        Account saved = openAccount("IT-478758", "2000", CUSTOMER_ID);

        Account found = accountRepository.findByAccountNumber("IT-478758").orElseThrow();
        assertThat(found.getId()).isEqualTo(saved.getId());
        assertThat(found.getBalance()).isEqualByComparingTo("2000");
        assertThat(found.getVersion()).isZero();
        assertThat(accountRepository.existsByAccountNumber("IT-478758")).isTrue();
        assertThat(accountRepository.findByCustomerId(CUSTOMER_ID)).extracting(Account::getAccountNumber)
                .containsExactly("IT-478758");
    }

    @Test
    @DisplayName("rejects saving an account read before a concurrent update (optimistic locking)")
    void rejectsStaleAccountUpdate() {
        openAccount("IT-225487", "100", CUSTOMER_ID);
        Account firstReader = accountRepository.findByAccountNumber("IT-225487").orElseThrow();
        Account secondReader = accountRepository.findByAccountNumber("IT-225487").orElseThrow();

        firstReader.register(new BigDecimal("-100"), LocalDateTime.now());
        Account updated = accountRepository.save(firstReader);
        assertThat(updated.getVersion()).isEqualTo(1L);

        secondReader.register(new BigDecimal("-100"), LocalDateTime.now());
        assertThatThrownBy(() -> accountRepository.save(secondReader))
                .isInstanceOf(OptimisticLockingFailureException.class);
    }

    @Test
    @DisplayName("finds a customer's transactions within a date range, oldest first, across their accounts")
    void findsCustomerTransactionsInDateRange() {
        Account savings = openAccount("IT-496825", "540", CUSTOMER_ID);
        Account checking = openAccount("IT-225488", "100", CUSTOMER_ID);
        Account otherCustomers = openAccount("IT-495878", "0", OTHER_CUSTOMER_ID);

        Transaction beforeRange = savings.register(new BigDecimal("-40"), LocalDateTime.of(2022, 2, 1, 10, 0));
        Transaction withdrawal = savings.register(new BigDecimal("-500"), LocalDateTime.of(2022, 2, 8, 10, 0));
        Transaction deposit = checking.register(new BigDecimal("600"), LocalDateTime.of(2022, 2, 10, 10, 0));
        Transaction otherCustomer = otherCustomers.register(new BigDecimal("150"), LocalDateTime.of(2022, 2, 9, 10, 0));
        transactionRepository.save(beforeRange);
        Transaction savedWithdrawal = transactionRepository.save(withdrawal);
        Transaction savedDeposit = transactionRepository.save(deposit);
        transactionRepository.save(otherCustomer);

        List<Transaction> statement = transactionRepository.findByCustomerIdAndDateBetween(CUSTOMER_ID,
                LocalDateTime.of(2022, 2, 5, 0, 0), LocalDateTime.of(2022, 2, 10, 23, 59, 59));

        assertThat(statement).extracting(Transaction::getId)
                .containsExactly(savedWithdrawal.getId(), savedDeposit.getId());
        Transaction first = statement.getFirst();
        assertThat(first.getAccountNumber()).isEqualTo("IT-496825");
        assertThat(first.getType()).isEqualTo(TransactionType.WITHDRAWAL);
        assertThat(first.getAmount()).isEqualByComparingTo("-500");
        assertThat(first.getBalance()).isEqualByComparingTo("0");
        assertThat(transactionRepository.findById(savedDeposit.getId())).isPresent();
        assertThat(transactionRepository.findLatestByAccountNumber("IT-496825"))
                .get().extracting(Transaction::getId).isEqualTo(savedWithdrawal.getId());
    }

    @Test
    @DisplayName("saving a customer copy with an existing customerId replaces it")
    void savingCustomerReplacesExistingCopy() {
        customerRepository.save(new Customer(CUSTOMER_ID, "Marianela Montalvo"));
        customerRepository.save(new Customer(CUSTOMER_ID, "Marianela M. Montalvo"));

        Customer found = customerRepository.findByCustomerId(CUSTOMER_ID).orElseThrow();
        assertThat(found.name()).isEqualTo("Marianela M. Montalvo");
    }
}
