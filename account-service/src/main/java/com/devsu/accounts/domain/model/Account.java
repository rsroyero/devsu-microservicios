package com.devsu.accounts.domain.model;

import com.devsu.accounts.domain.exception.DomainValidationException;
import com.devsu.accounts.domain.exception.InsufficientBalanceException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Account {

    private final Long id;
    private final String accountNumber;
    private AccountType type;
    private final BigDecimal initialBalance;
    private BigDecimal balance;
    private boolean active;
    private final String customerId;
    // Optimistic lock: a concurrent update of the same account fails instead of overwriting the balance.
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

    public static Account open(String accountNumber, AccountType type, BigDecimal initialBalance,
                               boolean active, String customerId) {
        return new Account(null, accountNumber, type, initialBalance, initialBalance, active, customerId, null);
    }

    public static Account restore(Long id, String accountNumber, AccountType type, BigDecimal initialBalance,
                                  BigDecimal balance, boolean active, String customerId, Long version) {
        return new Account(id, accountNumber, type, initialBalance, balance, active, customerId, version);
    }

    public Transaction register(BigDecimal amount, LocalDateTime date) {
        BigDecimal newBalance = applyToBalance(balance, amount);
        return Transaction.create(accountNumber, date, amount, newBalance);
    }

    // Only the latest transaction can be amended: every transaction stores the balance left after it.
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

    public void setActive(boolean active) {
        this.active = active;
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
