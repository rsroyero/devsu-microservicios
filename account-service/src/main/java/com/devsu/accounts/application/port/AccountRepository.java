package com.devsu.accounts.application.port;

import com.devsu.accounts.domain.model.Account;

import java.util.List;
import java.util.Optional;

/**
 * Persistence port for accounts. Implemented by the infrastructure layer.
 */
public interface AccountRepository {

    /**
     * Saves the account. Fails if it was changed by someone else since it was read
     * (optimistic locking), so a concurrent update never overwrites the balance.
     */
    Account save(Account account);

    Optional<Account> findByAccountNumber(String accountNumber);

    List<Account> findAll();

    List<Account> findByCustomerId(String customerId);

    boolean existsByAccountNumber(String accountNumber);
}
