package com.devsu.accounts.infrastructure.config;

import com.devsu.accounts.application.port.AccountRepository;
import com.devsu.accounts.application.port.CustomerRepository;
import com.devsu.accounts.application.port.TransactionRepository;
import com.devsu.accounts.application.service.AccountService;
import com.devsu.accounts.application.service.CustomerSyncService;
import com.devsu.accounts.application.service.ReportService;
import com.devsu.accounts.application.service.TransactionService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers the application use cases as Spring beans, so the application layer
 * stays free of framework annotations.
 */
@Configuration
public class UseCaseConfig {

    @Bean
    public AccountService accountService(AccountRepository accountRepository,
                                         CustomerRepository customerRepository) {
        return new AccountService(accountRepository, customerRepository);
    }

    @Bean
    public TransactionService transactionService(AccountRepository accountRepository,
                                                 TransactionRepository transactionRepository) {
        return new TransactionService(accountRepository, transactionRepository);
    }

    @Bean
    public ReportService reportService(CustomerRepository customerRepository,
                                       AccountRepository accountRepository,
                                       TransactionRepository transactionRepository) {
        return new ReportService(customerRepository, accountRepository, transactionRepository);
    }

    @Bean
    public CustomerSyncService customerSyncService(CustomerRepository customerRepository) {
        return new CustomerSyncService(customerRepository);
    }
}
