package com.devsu.accounts.domain.model;

import com.devsu.accounts.domain.exception.DomainValidationException;
import com.devsu.accounts.domain.exception.InsufficientBalanceException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * A bank account ("cuenta"), owned by a customer of customer-service.
 *
 * <ul>
 *   <li>{@code accountNumber} is the unique business key.</li>
 *   <li>{@code initialBalance} is fixed at opening; {@code balance} is the current available
 *       balance and only changes through {@link #register}.</li>
 *   <li>{@code customerId} references the owner by its public id: the customer lives in
 *       another service, so there is no object reference to it.</li>
 *   <li>{@code version} is a concurrency token handled by persistence (optimistic locking):
 *       if two transactions update the same account at once, the second one fails instead of
 *       overwriting the balance. The domain only carries it.</li>
 * </ul>
 */
public class Account {

    private final Long id;
    private final String accountNumber;
    private AccountType type;
    private final BigDecimal initialBalance;
    private BigDecimal balance;
    private boolean active;
    private final String customerId;
    private final Long version;

    private Account(Long id, String accountNumber, AccountType type, BigDecimal initialBalance,
                    BigDecimal balance, boolean active, String customerId, Long version) {
        this.id = id;
        this.accountNumber = requireText(accountNumber, "accountNumber");
        this.type = requireNonNull(type, "type");
        this.initialBalance = requireNonNull(initialBalance, "initialBalance");
        this.balance = requireNonNull(balance, "balance");
        this.active = active;
        this.customerId = requireText(customerId, "customerId");
        this.version = version;
    }

    /**
     * Opens a new account: its current balance starts at the initial balance.
     */
    public static Account open(String accountNumber, AccountType type, BigDecimal initialBalance,
                               boolean active, String customerId) {
        return new Account(null, accountNumber, type, initialBalance, initialBalance, active, customerId, null);
    }

    /**
     * Rebuilds an existing account from its stored state (e.g. from the database).
     */
    public static Account restore(Long id, String accountNumber, AccountType type, BigDecimal initialBalance,
                                  BigDecimal balance, boolean active, String customerId, Long version) {
        return new Account(id, accountNumber, type, initialBalance, balance, active, customerId, version);
    }

    /**
     * Applies a signed amount to the balance (F2) and returns the resulting transaction.
     *
     * @throws InsufficientBalanceException if the balance would become negative ("Saldo no disponible", F3)
     */
    public Transaction register(BigDecimal amount, LocalDateTime date) {
        BigDecimal newBalance = applyToBalance(balance, amount);
        return Transaction.create(accountNumber, date, amount, newBalance);
    }

    /**
     * Replaces the amount of this account's latest transaction (F1 update): the old amount is
     * reverted and the new one applied. Only the latest one can be changed, because every
     * transaction stores the balance left after it.
     *
     * @param latest the latest transaction of this account
     * @throws InsufficientBalanceException if the balance would become negative ("Saldo no disponible", F3)
     */
    public Transaction amend(Transaction latest, BigDecimal newAmount) {
        BigDecimal newBalance = applyToBalance(balance.subtract(latest.getAmount()), newAmount);
        return Transaction.restore(latest.getId(), accountNumber, latest.getDate(), newAmount, newBalance);
    }

    private BigDecimal applyToBalance(BigDecimal startingBalance, BigDecimal amount) {
        requireNonNull(amount, "amount");
        if (amount.signum() == 0) {
            throw new DomainValidationException("amount must not be zero");
        }

        BigDecimal newBalance = startingBalance.add(amount);
        if (newBalance.signum() < 0) {
            throw new InsufficientBalanceException();
        }

        balance = newBalance;
        return newBalance;
    }

    public void changeType(AccountType type) {
        this.type = requireNonNull(type, "type");
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException(field + " is required");
        }
        return value.trim();
    }

    private static <T> T requireNonNull(T value, String field) {
        if (value == null) {
            throw new DomainValidationException(field + " is required");
        }
        return value;
    }

    public Long getId() {
        return id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public AccountType getType() {
        return type;
    }

    public BigDecimal getInitialBalance() {
        return initialBalance;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public boolean isActive() {
        return active;
    }

    public String getCustomerId() {
        return customerId;
    }

    public Long getVersion() {
        return version;
    }
}
