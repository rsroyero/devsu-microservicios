package com.devsu.accounts.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
