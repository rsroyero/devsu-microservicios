package com.devsu.accounts.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TransactionJpaRepository extends JpaRepository<TransactionEntity, Long> {

    Optional<TransactionEntity> findFirstByAccountAccountNumberOrderByIdDesc(String accountNumber);

    List<TransactionEntity> findByAccountCustomerIdAndDateBetweenOrderByDateAsc(
            String customerId, LocalDateTime from, LocalDateTime to);
}
