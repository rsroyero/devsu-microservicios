package com.devsu.accounts.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * A movement on an account ("movimiento").
 *
 * <p>{@code amount} is signed: positive for a deposit, negative for a withdrawal, and
 * {@code type} is derived from it. {@code balance} is the account balance right after this
 * transaction.</p>
 *
 * <p>New transactions are only created by {@link Account#register}, which is where the
 * balance rules live.</p>
 */
public class Transaction {

    private final Long id;
    private final String accountNumber;
    private final LocalDateTime date;
    private final TransactionType type;
    private final BigDecimal amount;
    private final BigDecimal balance;

    private Transaction(Long id, String accountNumber, LocalDateTime date, BigDecimal amount, BigDecimal balance) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.date = date;
        this.type = TransactionType.of(amount);
        this.amount = amount;
        this.balance = balance;
    }

    static Transaction create(String accountNumber, LocalDateTime date, BigDecimal amount, BigDecimal balance) {
        return new Transaction(null, accountNumber, date, amount, balance);
    }

    /**
     * Rebuilds an existing transaction from its stored state (e.g. from the database).
     */
    public static Transaction restore(Long id, String accountNumber, LocalDateTime date,
                                      BigDecimal amount, BigDecimal balance) {
        return new Transaction(id, accountNumber, date, amount, balance);
    }

    public Long getId() {
        return id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
