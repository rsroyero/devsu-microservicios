package com.devsu.accounts.infrastructure.persistence;

import com.devsu.accounts.domain.model.Account;
import com.devsu.accounts.domain.model.Customer;
import com.devsu.accounts.domain.model.Transaction;

/**
 * Translates between the domain model and its JPA representation.
 */
final class PersistenceMapper {

    private PersistenceMapper() {
    }

    static AccountEntity toEntity(Account account) {
        AccountEntity entity = new AccountEntity();
        entity.setId(account.getId());
        entity.setAccountNumber(account.getAccountNumber());
        entity.setType(account.getType());
        entity.setInitialBalance(account.getInitialBalance());
        entity.setBalance(account.getBalance());
        entity.setActive(account.isActive());
        entity.setCustomerId(account.getCustomerId());
        entity.setVersion(account.getVersion());
        return entity;
    }

    static Account toDomain(AccountEntity entity) {
        return Account.restore(
                entity.getId(),
                entity.getAccountNumber(),
                entity.getType(),
                entity.getInitialBalance(),
                entity.getBalance(),
                entity.isActive(),
                entity.getCustomerId(),
                entity.getVersion());
    }

    /**
     * @param account the managed entity of the account the transaction belongs to
     */
    static TransactionEntity toEntity(Transaction transaction, AccountEntity account) {
        TransactionEntity entity = new TransactionEntity();
        entity.setId(transaction.getId());
        entity.setAccount(account);
        entity.setDate(transaction.getDate());
        entity.setType(transaction.getType());
        entity.setAmount(transaction.getAmount());
        entity.setBalance(transaction.getBalance());
        return entity;
    }

    static Transaction toDomain(TransactionEntity entity) {
        return Transaction.restore(
                entity.getId(),
                entity.getAccount().getAccountNumber(),
                entity.getDate(),
                entity.getAmount(),
                entity.getBalance());
    }

    static CustomerEntity toEntity(Customer customer) {
        CustomerEntity entity = new CustomerEntity();
        entity.setCustomerId(customer.customerId());
        entity.setName(customer.name());
        return entity;
    }

    static Customer toDomain(CustomerEntity entity) {
        return new Customer(entity.getCustomerId(), entity.getName());
    }
}
