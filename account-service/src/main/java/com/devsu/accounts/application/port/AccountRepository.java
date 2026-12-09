package com.devsu.accounts.application.port;

import com.devsu.accounts.domain.model.Account;

import java.util.List;
import java.util.Optional;

public interface AccountRepository {

    Account save(Account account);

    Optional<Account> findByAccountNumber(String accountNumber);

    List<Account> findAll();

    List<Account> findByCustomerId(String customerId);
}
